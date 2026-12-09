export interface ToolCall {
  id: string;
  name: string;
  args: unknown;
  result?: string;
  isError?: boolean;
}

export default function ToolCallChip({ call }: { call: ToolCall }) {
  const pending = call.result === undefined;
  return (
    <details className="my-1 rounded-lg border border-slate-300 bg-white text-xs">
      <summary className="cursor-pointer select-none px-2 py-1 font-mono text-slate-700">
        {pending ? "⏳" : call.isError ? "❌" : "🔧"} {call.name}
      </summary>
      <div className="space-y-1 border-t border-slate-200 p-2 font-mono">
        <div>
          <span className="text-slate-500">args: </span>
          <pre className="whitespace-pre-wrap break-words">{JSON.stringify(call.args, null, 2)}</pre>
        </div>
        {!pending && (
          <div>
            <span className="text-slate-500">result: </span>
            <pre className="max-h-48 overflow-auto whitespace-pre-wrap break-words">{call.result}</pre>
          </div>
        )}
      </div>
    </details>
  );
}
