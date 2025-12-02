package org.leon.account.event.worker;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.concurrent.Executor;

@Slf4j
@Component
public class RedisQueueConsumerStarter {

    private final Executor redisConsumerExecutor;
    private final RedisQueueWorker worker;

    @Value("${event.choice.consumer.count:1}")
    private int consumerCount;

    public RedisQueueConsumerStarter(
            @Qualifier("redisConsumerExecutor") Executor executor,
            RedisQueueWorker worker) {
        this.redisConsumerExecutor = executor;
        this.worker = worker;
    }

    @PostConstruct
    public void startWorkers() {

        for (int i = 0; i < consumerCount; i++) {
            log.info("start worker {}", i);
            redisConsumerExecutor.execute(worker::runWorkerLoop);
        }
    }
}

