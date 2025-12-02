package org.leon.account.event.worker;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.leon.account.event.model.EventVoteRecord;
import org.leon.account.event.service.EventService;
import org.leon.account.event.vo.EventChoice;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Component
@Slf4j
public class RedisQueueWorker {

    private StringRedisTemplate redisTemplate; // 使用 StringRedisTemplate 更方便处理字符串
    private ObjectMapper objectMapper;
    private EventService eventService;

    public RedisQueueWorker(StringRedisTemplate redisTemplate, ObjectMapper objectMapper, EventService eventService) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
        this.eventService = eventService;
    }

    // 批处理相关参数（可以用 @Value 注入配置）
    private final int BATCH_SIZE = 5;
    private final long BATCH_TIMEOUT_MS = 1000;

    // 控制运行/停止
    private volatile boolean running = true;

    // 供外部线程池调用的主循环
    public void runWorkerLoop() {
        List<EventVoteRecord> batch = new ArrayList<>(BATCH_SIZE);
        long lastFlushTs = System.currentTimeMillis();

        // 注意：使用短超时的 BRPOP（1s），便于检查 running 标志进行优雅停机。
        final int brpopTimeoutSec = 1;

        while (running && !Thread.currentThread().isInterrupted()) {
            try {
                // 执行 BRPOP，并返回 List<byte[]>（[key, value]），或 null / empty on timeout
                List<byte[]> raw = redisTemplate.execute((RedisCallback<List<byte[]>>) (RedisConnection conn) ->
                        conn.listCommands().bRPop(brpopTimeoutSec, EventService.EVENT_CHOICE_QUEUE_KEY.getBytes(StandardCharsets.UTF_8))
                );

                if (raw == null || raw.size() < 2) {
                    // 超时未取到消息，检查批次超时
                    long now = System.currentTimeMillis();
                    if (!batch.isEmpty() && now - lastFlushTs >= BATCH_TIMEOUT_MS) {
                        flushBatch(batch);
                        lastFlushTs = now;
                    }
                    continue;
                }

                // raw[0] 是队列名，raw[1] 是消息体
                String json = new String(raw.get(1), StandardCharsets.UTF_8);

                // 尝试反序列化 — 若单条失败，不影响 batch 中其他消息
                try {
                    EventChoice choice = objectMapper.readValue(json, EventChoice.class);
                    log.info("receive choice: {}", choice);
                    if (choice == null
                            || choice.getUserId() == null
                            || choice.getEventId() == null
                            || choice.getOptionId() == null) {
                        log.warn("invalid message, skip: {}", json);
                    } else {
                        EventVoteRecord record = new EventVoteRecord();
                        record.setEventId(choice.getEventId());
                        record.setUserId(choice.getUserId());
                        record.setOptionId(choice.getOptionId());
                        batch.add(record);
                    }
                } catch (Exception ex) {
                    log.error("deserialize message failed, push to dead-letter: {}, err: {}", json, ex.getMessage());
                    // 可选：落到死信队列，便于排查
                    safePushToDeadLetter(json);
                }

                // 批量触发条件：达到 batch size 或 达到超时时间（在每次循环判断）
                long now = System.currentTimeMillis();
                if (batch.size() >= BATCH_SIZE || (now - lastFlushTs) >= BATCH_TIMEOUT_MS) {
                    if (!batch.isEmpty()) {
                        flushBatch(batch);
                        lastFlushTs = now;
                    }
                }

            } catch (Exception e) {
                log.error("worker loop unexpected error: ", e);
                // 防止错误导致 tight-loop，占用 CPU，短暂 sleep
                try {
                    TimeUnit.MILLISECONDS.sleep(200);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                }
            }
        }

        // 退出前 flush 剩余批次
        if (!batch.isEmpty()) {
            try {
                flushBatch(batch);
            } catch (Exception e) {
                log.error("flushBatch on shutdown failed: ", e);
            }
        }

        log.info("RedisQueueWorker stopped.");
    }

    private void flushBatch(List<EventVoteRecord> batch) {
        List<EventVoteRecord> toFlush = new ArrayList<>(batch);
        batch.clear();

        try {
            // 批量写入 DB，再用 Redis incrby 更新统计
            eventService.saveChoicesInBatch(toFlush);
        } catch (Exception e) {
            log.error("flushBatch failed, size={}, err={}", toFlush.size(), e.getMessage());
            // 失败处理策略：
            // 1) 可以重试 N 次（注意幂等性）
            // 2) 写入持久化失败队列 / 警告监控
            // 3) 将消息逐条回写到死信队列，便于人工/自动补偿
            try {
                for (EventVoteRecord r : toFlush) {
                    // 将原始消息重新序列化入死信或补偿队列（示例）
                    String json = objectMapper.writeValueAsString(r);
                    safePushToDeadLetter(json);
                }
            } catch (Exception ex) {
                log.error("push to dead-letter also failed: {}", ex.getMessage());
            }
        }
    }

    private void safePushToDeadLetter(String message) {
        try {
            redisTemplate.opsForList().leftPush("event:choice:dead", message);
        } catch (Exception e) {
            log.error("push dead-letter failed: {}", e.getMessage());
        }
    }

}
