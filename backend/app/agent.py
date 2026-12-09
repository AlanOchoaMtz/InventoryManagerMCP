import json
import os
from typing import Any, AsyncIterator

from anthropic import AsyncAnthropic
from mcp import ClientSession

SYSTEM_PROMPT = (
    "You are an assistant for managing clients, products and orders. "
    "Use the available tools to look up and change data; never invent records. "
    "Search before creating to avoid duplicates, and ask for confirmation before deleting anything."
)

MAX_ITERATIONS = 8


def to_anthropic_tools(mcp_tools: list[Any]) -> list[dict]:
    return [
        {
            "name": t.name,
            "description": t.description or "",
            "input_schema": t.input_schema,
        }
        for t in mcp_tools
    ]


def _result_text(result: Any) -> str:
    parts = [c.text for c in result.content if getattr(c, "type", None) == "text"]
    return "\n".join(parts)


async def run_agent(
    client: AsyncAnthropic,
    session: ClientSession,
    tools: list[dict],
    history: list[dict],
    user_message: str,
) -> AsyncIterator[dict]:
    """Runs the tool-calling loop, mutating `history`, yielding UI events."""
    model = os.getenv("ANTHROPIC_MODEL", "claude-sonnet-5-5")
    history.append({"role": "user", "content": user_message})

    for _ in range(MAX_ITERATIONS):
        response = await client.messages.create(
            model=model,
            max_tokens=1024,
            system=SYSTEM_PROMPT,
            tools=tools,
            messages=history,
        )
        history.append(
            {"role": "assistant", "content": [b.model_dump(exclude_none=True) for b in response.content]}
        )

        for block in response.content:
            if block.type == "text" and block.text:
                yield {"type": "text", "text": block.text}

        if response.stop_reason != "tool_use":
            yield {"type": "done"}
            return

        tool_results = []
        for block in response.content:
            if block.type != "tool_use":
                continue
            yield {"type": "tool_call", "id": block.id, "name": block.name, "args": block.input}
            try:
                result = await session.call_tool(block.name, block.input)
                text = _result_text(result)
                is_error = bool(result.is_error)
            except Exception as exc:  # tool/transport failure goes back to the model
                text, is_error = f"Tool call failed: {exc}", True
            yield {"type": "tool_result", "id": block.id, "name": block.name, "result": text, "isError": is_error}
            tool_results.append(
                {"type": "tool_result", "tool_use_id": block.id, "content": text, "is_error": is_error}
            )
        history.append({"role": "user", "content": tool_results})

    yield {"type": "error", "message": "Stopped: too many tool-call iterations."}
    yield {"type": "done"}
