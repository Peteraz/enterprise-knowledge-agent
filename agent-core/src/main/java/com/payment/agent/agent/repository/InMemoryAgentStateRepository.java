package com.payment.agent.agent.repository;

import com.payment.agent.agent.domain.model.AgentRunState;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import org.springframework.stereotype.Repository;

/**
 * 内存智能体状态仓储。
 */
@Repository
public class InMemoryAgentStateRepository implements AgentStateRepository {

    private final ConcurrentMap<String, AgentRunState> states = new ConcurrentHashMap<>();

    @Override
    public void save(AgentRunState state) {
        states.put(state.getRunId(), state);
    }

    @Override
    public Optional<AgentRunState> findByRunId(String runId) {
        return Optional.ofNullable(states.get(runId));
    }
}
