package com.payment.agent.common.ai;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

/**
 * 验证 AI 调用超时后会取消并中断执行中的任务。
 */
class AiCallExecutorTest {

    private final ThreadPoolTaskExecutor taskExecutor = createTaskExecutor();

    @AfterEach
    void tearDown() {
        taskExecutor.shutdown();
    }

    @Test
    void executeShouldInterruptTaskWhenTimeoutReached() throws InterruptedException {
        AiExecutionProperties properties = new AiExecutionProperties();
        properties.setCallTimeout(java.time.Duration.ofMillis(50));
        AiCallExecutor executor = new AiCallExecutor(taskExecutor, properties);
        CountDownLatch interrupted = new CountDownLatch(1);

        assertThrows(AiCallTimeoutException.class, () -> executor.execute(() -> {
            try {
                Thread.sleep(TimeUnit.SECONDS.toMillis(5));
                return "unexpected";
            } catch (InterruptedException exception) {
                interrupted.countDown();
                throw exception;
            }
        }));

        assertTrue(interrupted.await(1, TimeUnit.SECONDS));
    }

    private ThreadPoolTaskExecutor createTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(1);
        executor.setMaxPoolSize(1);
        executor.setQueueCapacity(1);
        executor.setThreadNamePrefix("ai-call-test-");
        executor.initialize();
        return executor;
    }
}
