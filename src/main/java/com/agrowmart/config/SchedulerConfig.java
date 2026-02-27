package com.agrowmart.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

@Configuration
@EnableScheduling
public class SchedulerConfig {

    private static final Logger log = LoggerFactory.getLogger(SchedulerConfig.class);

    @Bean
    public TaskScheduler taskScheduler() {
        ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();
        
        scheduler.setPoolSize(5);                    // ← adjust based on number of jobs
        scheduler.setThreadNamePrefix("agrowmart-sched-");
        scheduler.setErrorHandler(t -> {
            log.error("Scheduled task failed", t);
            // Optional: send alert to Slack/Email/Sentry here
        });
        scheduler.setWaitForTasksToCompleteOnShutdown(true);
        scheduler.setAwaitTerminationSeconds(30);
        
        log.info("Custom ThreadPoolTaskScheduler initialized with pool size: {}", scheduler.getPoolSize());
        
        return scheduler;
    }
}