package org.leon.account.configuration;

import com.relops.snowflake.Snowflake;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ToolBeansConfiguration {

    @Bean
    public Snowflake snowflake() {
        return new Snowflake(1);
    }
}
