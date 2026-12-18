export default function SectionHeading({ eyebrow, title, description, action }) {
  return (
    <div className="flex items-start justify-between gap-4 border-b border-rule pb-3">
      <div>
        <p className="text-[11px] font-semibold uppercase tracking-[0.14em] text-ink-faint">
          {eyebrow}
        </p>
        <h2 className="mt-1 text-lg font-semibold text-ink">{title}</h2>
        {description && <p className="mt-1 text-sm text-ink-faint">{description}</p>}
      </div>
      {action}
    </div>
  );
}
