package org.leon.account.event.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.leon.account.event.mapper.EventMapper;
import org.leon.account.event.mapper.EventOptionMapper;
import org.leon.account.event.mapper.EventVoteRecordMapper;
import org.leon.account.event.model.Event;
import org.leon.account.event.model.EventOption;
import org.leon.account.event.model.EventVoteRecord;
import org.leon.account.event.service.EventService;
import org.leon.account.event.vo.EventChoice;
import org.leon.account.event.vo.MakeChoiceResponse;
import org.leon.account.event.vo.CreateEventRequest;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.MessageFormat;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class EventServiceImpl implements EventService {

    private final EventMapper eventMapper;
    private final EventOptionMapper eventOptionMapper;
    private final EventVoteRecordMapper  eventVoteRecordMapper;
    private final StringRedisTemplate redisTemplate;

    private final ObjectMapper objectMapper =  new ObjectMapper();

    // 指定 Event 已经做出选择的 user 集合, 其中占位符要替换为 event_id
    private final String EVENT_USER_ID_SET_KEY_PATTERN = "event:{0}:users:set";

    // 指定 Event 下指定 option 的统计数量
    private final String EVENT_OPTION_KEY_PATTERN = "event:{0}:option:{1}:counter";

    public EventServiceImpl(EventMapper eventMapper, EventOptionMapper eventOptionMapper,
                            EventVoteRecordMapper eventVoteRecordMapper, StringRedisTemplate stringRedisTemplate) {
        this.eventMapper = eventMapper;
        this.eventOptionMapper = eventOptionMapper;
        this.eventVoteRecordMapper = eventVoteRecordMapper;
        this.redisTemplate = stringRedisTemplate;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveEvent(CreateEventRequest eventVo) {
        Event event = eventVo.getEvent();
        event.setStartTime(LocalDateTime.now().minusDays(1));
        event.setEndTime(LocalDateTime.now().plusDays(10));
        eventMapper.insert(event);

        List<EventOption> options = eventVo.getOptions();
        for (EventOption option : options) {
            option.setEventId(event.getEventId());
        }
        eventOptionMapper.insert(options);
    }

    @Override
    public MakeChoiceResponse makeChoice(Long eventId, Long optionId, Long userId) {
        MakeChoiceResponse resp = new  MakeChoiceResponse();
        String userSetKey = MessageFormat.format(EVENT_USER_ID_SET_KEY_PATTERN, eventId);
        // 尝试写入 redis set, 如果能写成功, 则表示还没有进行过选择
        Long addAffectCount = redisTemplate.opsForSet().add(userSetKey, userId.toString());
        if (addAffectCount == null || addAffectCount == 0) {
            log.info("user has made choice already");
            resp.setSuccess(false);
            resp.setMessage("user has made choice already");
            return resp;
        }
        // 写入队列
        try {
            EventChoice choice = new EventChoice(eventId, optionId, userId);
            redisTemplate.opsForList().leftPush(EVENT_CHOICE_QUEUE_KEY, objectMapper.writeValueAsString(choice));
            resp.setSuccess(true);
            resp.setMessage("success");
        } catch (JsonProcessingException e) {
            log.error("json serialize error{}", e.getMessage());
            resp.setSuccess(false);
            resp.setMessage("something went wrong, try later");
        }
        return resp;
    }

    @Override
    public Map<String, String> statChoice(Long eventId) {
        Map<String, String> retMap = new HashMap<>();
        QueryWrapper<EventOption> queryWrapper = new QueryWrapper<>();
        queryWrapper.allEq(Map.of("event_id", eventId));
        List<EventOption> eventOptions = eventOptionMapper.selectList(queryWrapper);
        for (EventOption option : eventOptions) {
            String key = MessageFormat.format(EVENT_OPTION_KEY_PATTERN, option.getEventId(), option.getOptionId());
            String count = redisTemplate.opsForValue().get(key);
            retMap.put(option.getOptionId() + ". " + option.getOptionText(), count);
        }
        return retMap;
    }

    @Override
    public void saveChoicesInBatch(List<EventVoteRecord> list) {
        eventVoteRecordMapper.insert(list);
        Map<String, Integer> map = new HashMap<>();
        for (EventVoteRecord record : list) {
            String key = MessageFormat.format(EVENT_OPTION_KEY_PATTERN, record.getEventId(), record.getOptionId());
            map.put(key, map.getOrDefault(key, 0) + 1);
        }
        for (Map.Entry<String, Integer> entry : map.entrySet()) {
            log.info("statistic key: {}, increase value: {}", entry.getKey(),  entry.getValue());
            redisTemplate.opsForValue().increment(entry.getKey(),  entry.getValue());
        }
    }

}
