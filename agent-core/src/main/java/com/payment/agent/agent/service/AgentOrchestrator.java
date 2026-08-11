package com.payment.agent.agent.service;

import com.payment.agent.agent.api.request.AgentChatRequest;
import com.payment.agent.agent.api.response.AgentChatResponse;
import java.util.function.Consumer;

/**
 * 智能体编排服务接口。
 */
public interface AgentOrchestrator {

    AgentChatResponse run(AgentChatRequest request);

    AgentChatResponse stream(AgentChatRequest request, Consumer<String> onDelta);
}
