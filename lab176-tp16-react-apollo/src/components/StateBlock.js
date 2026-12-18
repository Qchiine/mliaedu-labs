export default function StateBlock({ tone = 'neutral', title, message, onRetry }) {
  const isError = tone === 'error';
  return (
    <div className="flex flex-col items-center justify-center rounded-xl border border-dashed border-rule bg-surface/60 px-6 py-10 text-center">
      <p className={`text-sm font-semibold ${isError ? 'text-danger' : 'text-ink'}`}>{title}</p>
      {message && <p className="mt-1 max-w-md text-xs leading-relaxed text-ink-faint">{message}</p>}
      {onRetry && (
        <button
          type="button"
          onClick={onRetry}
          className="mt-4 rounded-lg border border-rule-strong px-3 py-1.5 text-xs font-semibold text-ink transition hover:border-accent hover:text-accent"
        >
          Réessayer
        </button>
      )}
    </div>
  );
}
