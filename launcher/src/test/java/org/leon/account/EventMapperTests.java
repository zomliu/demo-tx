package org.leon.account;

import org.junit.jupiter.api.Test;
import org.leon.account.event.mapper.EventMapper;
import org.leon.account.event.mapper.EventOptionMapper;
import org.leon.account.event.mapper.EventVoteRecordMapper;
import org.leon.account.event.model.Event;
import org.leon.account.event.model.EventOption;
import org.leon.account.event.model.EventVoteRecord;
import org.leon.account.event.service.EventService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@SpringBootTest
public class EventMapperTests {


    @Autowired
    private EventMapper eventMapper;
    @Autowired
    private EventOptionMapper  eventOptionMapper;
    @Autowired
    private EventVoteRecordMapper  eventVoteRecordMapper;
    @Autowired
    private EventService eventService;

    @Test
    public void testSaveRecordByBatch() {
        List<EventVoteRecord> list = new ArrayList<>();
        EventVoteRecord r1 = new EventVoteRecord();
        r1.setUserId(1001L);
        r1.setEventId(1L);
        r1.setOptionId(1L);
        EventVoteRecord r2 = new EventVoteRecord();
        r2.setUserId(1002L);
        r2.setEventId(1L);
        r2.setOptionId(2L);
        EventVoteRecord r3 = new EventVoteRecord();
        r3.setUserId(1003L);
        r3.setEventId(1L);
        r3.setOptionId(3L);
        list.add(r1);
        list.add(r2);
        list.add(r3);
        eventService.saveChoicesInBatch(list);
    }

    @Test
    public void testEventMapperInsert() {
        Event event = new Event();
        event.setTitle("游戏偏好问卷调查");
        event.setDescription("调查统计玩家对不同游戏的偏好");
        event.setStartTime(LocalDateTime.now().minusDays(1));
        event.setEndTime(LocalDateTime.now().plusDays(1));

        eventMapper.insert(event);
    }

    @Test
    public void testEventOptionInsert() {
        EventOption o1 = new EventOption();
        EventOption o2 = new EventOption();
        EventOption o3 = new EventOption();

        o1.setEventId(1L);
        o1.setOptionText("策略类");

        o2.setEventId(1L);
        o2.setOptionText("射击动作类");

        o3.setEventId(1L);
        o3.setOptionText("MMO");

        List<EventOption> list = List.of(o1, o2, o3);
        eventOptionMapper.insert(list);
    }

    @Test
    public void testEventVoteRecordInsert() {
        EventVoteRecord o1 = new EventVoteRecord();
        EventVoteRecord o2 = new EventVoteRecord();
        EventVoteRecord o3 = new EventVoteRecord();

        o1.setEventId(1L);
        o1.setOptionId(1L);
        o1.setUserId(1001L);
        o2.setEventId(1L);
        o2.setOptionId(1L);
        o2.setUserId(1002L);
        o3.setEventId(1L);
        o3.setOptionId(2L);
        o3.setUserId(1003L);

        List<EventVoteRecord> list = List.of(o1, o2, o3);
        eventVoteRecordMapper.insert(list);
    }

}
