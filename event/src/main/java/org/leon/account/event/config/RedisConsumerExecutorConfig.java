package org.leon.account.event.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

@Configuration
public class RedisConsumerExecutorConfig {

    @Bean(name = "redisConsumerExecutor")
    public Executor redisConsumerExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);       // 一般CPU核数或业务量挂钩, 这里可以小一点
        executor.setMaxPoolSize(4);
        executor.setQueueCapacity(0);      // 不排队，所有任务抢占线程
        executor.setThreadNamePrefix("redis-consumer-");
        executor.setAllowCoreThreadTimeOut(false);
        executor.initialize();
        return executor;
    }
}
