import json
import logging
import os
from pathlib import Path
from contextlib import asynccontextmanager

from anthropic import APIConnectionError, AsyncAnthropic, AuthenticationError
from dotenv import load_dotenv
from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware
from fastapi.responses import StreamingResponse
from mcp import ClientSession
from mcp.client.sse import sse_client
from pydantic import BaseModel, Field

from .agent import run_agent, to_anthropic_tools

# Local runs share the single root .env; in Docker the variables come from compose.
load_dotenv(Path(__file__).resolve().parents[2] / ".env")
log = logging.getLogger("trupper.chat")
logging.basicConfig(level=logging.INFO)

MCP_URL = os.getenv("MCP_URL", "http://localhost:8080/sse")

MISSING_KEY_MSG = (
    "ANTHROPIC_API_KEY is not set. Add it to the root .env file (run start.ps1, "
    "which asks for it) and restart the services."
)

state: dict = {"histories": {}}


@asynccontextmanager
async def mcp_session():
    """Fresh MCP session per use: a long-lived SSE stream goes stale when idle."""
    async with sse_client(MCP_URL) as (read, write):
        async with ClientSession(read, write) as session:
            await session.initialize()
            yield session


@asynccontextmanager
async def lifespan(app: FastAPI):
    key = os.getenv("ANTHROPIC_API_KEY", "")
    state["client"] = AsyncAnthropic(api_key=key) if key.startswith("sk-ant-") else None
    if state["client"] is None:
        log.error(MISSING_KEY_MSG)
    yield


app = FastAPI(title="Trupper Chat API", lifespan=lifespan)
app.add_middleware(
    CORSMiddleware,
    allow_origins=os.getenv("CORS_ORIGINS", "http://localhost:5173").split(","),
    allow_methods=["*"],
    allow_headers=["*"],
)


class ChatRequest(BaseModel):
    conversationId: str = Field(min_length=1)
    message: str = Field(min_length=1)


def describe_error(exc: BaseException) -> str:
    """Unwrap anyio/ExceptionGroup nesting and give a readable message."""
    while isinstance(exc, BaseExceptionGroup) and exc.exceptions:
        exc = exc.exceptions[0]
    if isinstance(exc, AuthenticationError):
        return "Anthropic rejected the API key (401). Update ANTHROPIC_API_KEY in .env (run start.ps1) and restart."
    if isinstance(exc, APIConnectionError):
        return "Could not reach the Anthropic API. Check the internet connection."
    if isinstance(exc, (ConnectionError, OSError)):
        return f"Could not reach the Trupper Java service at {MCP_URL}: {exc}"
    return f"Chat failed: {exc}"


def sse(event: dict) -> str:
    return f"data: {json.dumps(event, default=str)}\n\n"


@app.get("/api/health")
async def health():
    try:
        async with mcp_session() as session:
            tools = (await session.list_tools()).tools
        return {"status": "ok", "mcpConnected": True, "tools": len(tools), "apiKeyConfigured": state["client"] is not None}
    except Exception as exc:
        return {"status": "degraded", "mcpConnected": False, "tools": 0, "error": str(exc)}


@app.post("/api/chat")
async def chat(req: ChatRequest):
    async def stream():
        if state["client"] is None:
            yield sse({"type": "error", "message": MISSING_KEY_MSG})
            yield sse({"type": "done"})
            return
        history = state["histories"].setdefault(req.conversationId, [])
        try:
            async with mcp_session() as session:
                tools = to_anthropic_tools((await session.list_tools()).tools)
                async for event in run_agent(state["client"], session, tools, history, req.message):
                    yield sse(event)
        except Exception as exc:
            log.exception("Agent failure")
            yield sse({"type": "error", "message": describe_error(exc)})
            yield sse({"type": "done"})

    return StreamingResponse(stream(), media_type="text/event-stream")
