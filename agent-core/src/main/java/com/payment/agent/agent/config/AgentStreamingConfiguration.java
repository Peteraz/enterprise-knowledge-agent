package com.payment.agent.agent.config;

import java.util.concurrent.ThreadPoolExecutor;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

/**
 * SSE 任务独立线程池，防止慢客户端或长流式回答挤占 AI 调用线程。
 */
@Configuration
@EnableConfigurationProperties({AgentStreamingProperties.class, AgentIntentRoutingProperties.class})
public class AgentStreamingConfiguration {

    @Bean(name = "agentSseTaskExecutor")
    public ThreadPoolTaskExecutor agentSseTaskExecutor(AgentStreamingProperties properties) {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(properties.getCorePoolSize());
        executor.setMaxPoolSize(properties.getMaxPoolSize());
        executor.setQueueCapacity(properties.getQueueCapacity());
        executor.setThreadNamePrefix("agent-sse-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.AbortPolicy());
        executor.setWaitForTasksToCompleteOnShutdown(false);
        executor.setAwaitTerminationSeconds(5);
        return executor;
    }
}
