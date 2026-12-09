import { useEffect, useRef } from "react";
import MessageBubble, { Message } from "./MessageBubble";

export default function ChatWindow({ messages, busy }: { messages: Message[]; busy: boolean }) {
  const endRef = useRef<HTMLDivElement>(null);
  useEffect(() => {
    endRef.current?.scrollIntoView({ behavior: "smooth" });
  }, [messages, busy]);

  return (
    <div className="flex-1 space-y-3 overflow-y-auto p-4">
      {messages.length === 0 && (
        <p className="mt-10 text-center text-sm text-slate-500">
          Try: “list products” or “create an order with 3 Martillo for client 1”.
        </p>
      )}
      {messages.map((m) => (
        <MessageBubble key={m.id} message={m} />
      ))}
      {busy && <p className="text-xs text-slate-500">Thinking…</p>}
      <div ref={endRef} />
    </div>
  );
}
