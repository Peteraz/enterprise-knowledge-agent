# Agent Module

## Endpoint

```bash
curl -X POST "http://localhost:8080/api/agent/chat" \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d "{\"message\":\"订单10086退款失败怎么办？\",\"spaceId\":1}"
```

## Execution Flow

```text
START
  -> Thought: intent recognition
  -> Thought: decide whether tools are required
  -> Action: payment.order.query
  -> Observation: order/refund/error-code state
  -> Action: payment.error-code.lookup
  -> Observation: error meaning and handling suggestion
  -> Action: knowledge.search
  -> Observation: SOP chunks
  -> Thought: final reasoning
  -> Observation: final answer
```

## Why This Is Agent, Not Plain Chat

Plain chat sends a user question to the LLM and returns a model answer. It has no durable task state, no external action, no explicit observations, and no reliable way to explain how it reached the answer.

This Agent keeps an execution state and follows a ReAct-style loop:

- `Thought`: analyze intent and decide next step.
- `Action`: call a specific tool or retrieval capability.
- `Observation`: record the external result.

The final answer is generated only after combining tool observations and retrieved SOP chunks. This makes the workflow more auditable, extensible and closer to enterprise support operations.

## Tool Calling

Payment tools are Spring AI tools annotated with `@Tool`:

- `payment.order.query`
- `payment.error-code.lookup`

The current orchestrator executes the tools explicitly so the ReAct trace can be persisted and returned. Later, the same tool beans can also be exposed through Spring AI `ChatClient.tools(...)` or MCP.
