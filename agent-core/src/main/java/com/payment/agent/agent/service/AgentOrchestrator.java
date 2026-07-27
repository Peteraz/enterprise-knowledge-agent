package com.payment.agent.agent.service;

import com.payment.agent.agent.api.request.AgentChatRequest;
import com.payment.agent.agent.api.response.AgentChatResponse;
import java.util.function.Consumer;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Agent orchestration service.
 */
public interface AgentOrchestrator {

    AgentChatResponse run(AgentChatRequest request);

    AgentChatResponse stream(AgentChatRequest request, Consumer<String> onDelta);
}
