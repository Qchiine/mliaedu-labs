const STYLES = {
  courant: 'bg-accent-soft text-accent-dark',
  epargne: 'bg-warning-soft text-warning',
  depot: 'bg-accent-soft text-accent-dark',
  retrait: 'bg-danger-soft text-danger',
  neutral: 'bg-paper text-ink-faint border border-rule',
};

export default function Tag({ tone = 'neutral', children }) {
  const style = STYLES[tone] || STYLES.neutral;
  return (
    <span
      className={`inline-flex items-center rounded-full px-2.5 py-0.5 text-[10px] font-semibold uppercase tracking-[0.08em] ${style}`}
    >
      {children}
    </span>
  );
}
