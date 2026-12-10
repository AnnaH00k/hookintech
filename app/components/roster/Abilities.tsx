import type { Developer, Stat } from "@/data/team";

const STAT_PADS = 10;
/** Width of a pad and the gap after it, in pixels. */
const PAD_STEP = 13;

function StatBar({ label, value }: Stat) {
  const pads = Math.max(STAT_PADS, value);
  return (
    <div className="flex items-center justify-between gap-4">
      <dt className="text-moss">{label}</dt>
      <dd
        className="flex items-center gap-[3px]"
        // Pads past the last one hang over, so all bars start in line.
        style={{ marginRight: (STAT_PADS - pads) * PAD_STEP }}
      >
        <span className="sr-only">
          {value} of {STAT_PADS}
        </span>
        {Array.from({ length: pads }, (_, pad) => (
          <span
            key={pad}
            aria-hidden
            className={`h-4 w-2.5 rounded-[2px] ${pad < value ? "stat-pad bg-spring" : "bg-edge"}`}
            style={{ animationDelay: `${0.2 + pad * 0.05}s` }}
          />
        ))}
      </dd>
    </div>
  );
}

/** Special move and stats. */
export default function Abilities({ move, stats }: Developer) {
  return (
    <>
      <p className="text-moss">Special move</p>
      <p className="font-display text-2xl font-bold text-cream">{move.name}</p>
      <dl className="mt-3 space-y-1.5">
        {stats.map((stat) => (
          <StatBar key={stat.label} {...stat} />
        ))}
      </dl>
    </>
  );
}
