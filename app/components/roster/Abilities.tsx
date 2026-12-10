import type { Developer, Stat } from "@/data/team";

const STAT_PADS = 10;

function StatBar({ label, value }: Stat) {
  return (
    <div className="flex items-center justify-between gap-4">
      <dt className="text-moss">{label}</dt>
      <dd className="flex items-center gap-[3px]">
        <span className="sr-only">
          {value} of {STAT_PADS}
        </span>
        {Array.from({ length: STAT_PADS }, (_, pad) => (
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

/** Skills, or special move and stats. */
export default function Abilities({ move, stats, skills }: Developer) {
  return (
    <>
      {move && (
        <>
          <p className="text-moss">Special move</p>
          <p className="font-display text-2xl font-bold text-cream">{move.name}</p>
        </>
      )}
      {stats && (
        <dl className="mt-3 space-y-1.5">
          {stats.map((stat) => (
            <StatBar key={stat.label} {...stat} />
          ))}
        </dl>
      )}
      {skills && (
        <>
          <p className="text-moss">Skills</p>
          <ul className="mt-1 font-display text-xl font-bold leading-snug text-cream">
            {skills.map((skill) => (
              <li key={skill}>{skill}</li>
            ))}
          </ul>
        </>
      )}
    </>
  );
}
