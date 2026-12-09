import ReactMarkdown from "react-markdown";
import ToolCallChip, { ToolCall } from "./ToolCallChip";

export interface Message {
  id: string;
  role: "user" | "assistant";
  text: string;
  tools: ToolCall[];
  error?: string;
}

export default function MessageBubble({ message }: { message: Message }) {
  const isUser = message.role === "user";
  return (
    <div className={`flex ${isUser ? "justify-end" : "justify-start"}`}>
      <div
        className={`max-w-[80%] rounded-2xl px-4 py-2 text-sm shadow-sm ${
          isUser ? "bg-indigo-600 text-white" : "bg-white text-slate-800"
        }`}
      >
        {message.tools.map((t) => (
          <ToolCallChip key={t.id} call={t} />
        ))}
        {message.text && (
          <div className="prose prose-sm max-w-none whitespace-pre-wrap">
            <ReactMarkdown>{message.text}</ReactMarkdown>
          </div>
        )}
        {message.error && <p className="mt-1 text-red-600">⚠ {message.error}</p>}
      </div>
    </div>
  );
}
