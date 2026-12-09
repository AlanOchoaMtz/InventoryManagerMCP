import { useState } from "react";
import { getConversationId, newConversationId, streamChat, ChatEvent } from "./api";
import ChatWindow from "./components/ChatWindow";
import Composer from "./components/Composer";
import { Message } from "./components/MessageBubble";

export default function App() {
  const [conversationId, setConversationId] = useState(getConversationId);
  const [messages, setMessages] = useState<Message[]>([]);
  const [busy, setBusy] = useState(false);

  function updateAssistant(id: string, fn: (m: Message) => Message) {
    setMessages((ms) => ms.map((m) => (m.id === id ? fn(m) : m)));
  }

  function applyEvent(id: string, e: ChatEvent) {
    updateAssistant(id, (m) => {
      switch (e.type) {
        case "text":
          return { ...m, text: m.text ? `${m.text}\n\n${e.text}` : e.text };
        case "tool_call":
          return { ...m, tools: [...m.tools, { id: e.id, name: e.name, args: e.args }] };
        case "tool_result":
          return {
            ...m,
            tools: m.tools.map((t) => (t.id === e.id ? { ...t, result: e.result, isError: e.isError } : t)),
          };
        case "error":
          return { ...m, error: e.message };
        default:
          return m;
      }
    });
  }

  async function send(text: string) {
    const assistantId = crypto.randomUUID();
    setMessages((ms) => [
      ...ms,
      { id: crypto.randomUUID(), role: "user", text, tools: [] },
      { id: assistantId, role: "assistant", text: "", tools: [] },
    ]);
    setBusy(true);
    try {
      await streamChat(conversationId, text, (e) => applyEvent(assistantId, e));
    } catch (err) {
      applyEvent(assistantId, { type: "error", message: err instanceof Error ? err.message : String(err) });
    } finally {
      setBusy(false);
    }
  }

  function reset() {
    setConversationId(newConversationId());
    setMessages([]);
  }

  return (
    <div className="mx-auto flex h-screen max-w-2xl flex-col bg-slate-50 shadow-lg">
      <header className="flex items-center justify-between border-b border-slate-200 bg-white px-4 py-3">
        <h1 className="text-lg font-semibold text-slate-800">Trupper Chat</h1>
        <button onClick={reset} className="rounded-md border border-slate-300 px-2 py-1 text-xs text-slate-600">
          New chat
        </button>
      </header>
      <ChatWindow messages={messages} busy={busy} />
      <Composer disabled={busy} onSend={send} />
    </div>
  );
}
