interface StoryProps {
  name: string;
  headline: string;
  story: string;
  facts: string[];
}

/** The text side of a project chapter. */
export default function Story({ name, headline, story, facts }: StoryProps) {
  return (
    <div className="[text-shadow:0_0_24px_#0A1109,0_0_8px_#0A1109]">
      <p className="text-lg font-semibold text-spring">{name}</p>
      <h2 className="mt-3 font-display text-4xl font-bold leading-tight text-cream text-balance xl:text-5xl">
        {headline}
      </h2>
      {story && <p className="mt-6 max-w-[60ch] text-lg leading-relaxed text-moss">{story}</p>}
      <ul className="mt-6 max-w-[60ch] space-y-3 text-base text-cream">
        {facts.map((fact) => (
          <li key={fact} className="border-l-2 border-greeny pl-4">
            {fact}
          </li>
        ))}
      </ul>
    </div>
  );
}
