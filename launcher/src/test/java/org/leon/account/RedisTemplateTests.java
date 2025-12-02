package org.leon.account;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.leon.account.event.mapper.EventMapper;
import org.leon.account.event.mapper.EventOptionMapper;
import org.leon.account.event.mapper.EventVoteRecordMapper;
import org.leon.account.event.model.Event;
import org.leon.account.event.model.EventOption;
import org.leon.account.event.model.EventVoteRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@SpringBootTest
public class RedisTemplateTests {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    public void test() {
        try {
            String key = "event:1:user";
            Map<String, Integer> map = Map.of("event_id", 1, "option", 1);
            stringRedisTemplate.opsForList().leftPush(key, objectMapper.writeValueAsString(map));
            String ret = stringRedisTemplate.opsForList().rightPop(key);
            System.out.println("rpop" + ret);

            String key1 = "event:2:option:1";
            Long increment = stringRedisTemplate.opsForValue().increment(key1);
            System.out.println("increment = " + increment);

            String key2 = "event:3:users";
            Long setCount = stringRedisTemplate.opsForSet().add(key2, "1001");
            System.out.println("add result: " + setCount);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testListPop() {
        String key = "event:1:user:null";
        String ret = stringRedisTemplate.opsForList().rightPop(key);
        System.out.println("rpop" + ret);
    }

}
