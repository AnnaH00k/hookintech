import type { Developer } from "@/data/team";

const SKILLS = [
  { title: "Native app development", details: ["Kotlin Multiplatform, Java, Swift"] },
  { title: "Web development", details: ["HTML, CSS, TypeScript", "React, Next.js, Tailwind CSS"] },
  { title: "Media creation", details: ["Canva, Adobe, Figma, Da Vinci Resolve"] },
  { title: "VR development", details: ["Unreal Engine 5 with C++", "Hand tracking, Meta Quest 2"] },
];

const Heading = ({ children }: { children: string }) => (
  <h4 className="mb-4 font-display text-2xl font-bold text-cream">{children}</h4>
);

/** Anna's tech stack. */
function LeadFile() {
  return (
    <>
      <Heading>Tech stack</Heading>
      <dl className="grid gap-x-8 gap-y-5 sm:grid-cols-2 lg:grid-cols-4">
        {SKILLS.map(({ title, details }) => (
          <div key={title} className="border-l-2 border-greeny pl-4">
            <dt className="font-semibold text-cream">{title}</dt>
            {details.map((detail) => (
              <dd key={detail} className="text-moss">
                {detail}
              </dd>
            ))}
          </div>
        ))}
      </dl>
    </>
  );
}

/** More about the chosen developer. */
export default function DeveloperFile({ name, move, record }: Developer) {
  if (!record) return <LeadFile />;
  return (
    <div className="grid gap-10 md:grid-cols-2 md:gap-16">
      {move && (
        <div>
          <Heading>{move.name}</Heading>
          <p className="max-w-[45ch] text-lg leading-relaxed text-moss">{move.description}</p>
        </div>
      )}
      <div>
        <Heading>{`${name} at work`}</Heading>
        <ul className="space-y-3 text-moss">
          {record.map((entry) => (
            <li key={entry} className="border-l-2 border-greeny pl-4">
              {entry}
            </li>
          ))}
        </ul>
      </div>
    </div>
  );
}
