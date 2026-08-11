package com.payment.agent.common.ai;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.task.AsyncTaskExecutor;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.stereotype.Component;

/**
 * 为阻塞式 AI 调用提供统一的有界执行、超时和中断取消控制。
 */
@Component
public class AiCallExecutor {

    private final AsyncTaskExecutor taskExecutor;
    private final AiExecutionProperties properties;

    public AiCallExecutor(
            @Qualifier("aiCallTaskExecutor") AsyncTaskExecutor taskExecutor,
            AiExecutionProperties properties
    ) {
        this.taskExecutor = taskExecutor;
        this.properties = properties;
    }

    public <T> T execute(Callable<T> task) {
        Future<T> future;
        try {
            future = taskExecutor.submit(task);
        } catch (TaskRejectedException exception) {
            throw new IllegalStateException("AI 调用线程池已满，请稍后重试", exception);
        }

        try {
            return future.get(properties.getCallTimeout().toMillis(), TimeUnit.MILLISECONDS);
        } catch (TimeoutException exception) {
            future.cancel(true);
            throw new AiCallTimeoutException();
        } catch (InterruptedException exception) {
            future.cancel(true);
            Thread.currentThread().interrupt();
            throw new AiCallCancelledException();
        } catch (ExecutionException exception) {
            Throwable cause = exception.getCause();
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            throw new IllegalStateException("AI 调用失败", cause);
        }
    }
}
