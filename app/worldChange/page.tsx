import Link from "next/link";
import {
  Scales,
  Heart,
  GraduationCap,
  Tree,
  Lightning,
  Carrot,
  Fish,
  Rocket,
} from "@phosphor-icons/react/dist/ssr";
import type { Icon as IconType } from "@phosphor-icons/react";
import PageShell from "../components/PageShell";
import { buttonClass } from "../components/landing/ButtonLink";

interface Initiative {
  id: string;
  title: string;
  description: string;
  Icon: IconType;
  startingPoints: string[];
  relatedLink?: { text: string; href: string };
}

const INITIATIVES: Initiative[] = [
  {
    id: "knowledge",
    title: "Knowledge Access",
    description:
      "Making education and information freely accessible to everyone, everywhere.",
    Icon: GraduationCap,
    startingPoints: [
      "Open Education Resources",
      "Digital Libraries",
      "Skill-Sharing Platforms",
      "Global Learning Networks",
    ],
    relatedLink: { text: "Explore Hooked0nStudys", href: "/hooked0nstudys" },
  },
  {
    id: "politics",
    title: "Scientific Politics",
    description:
      "Transforming governance through evidence-based decision making and technological innovation.",
    Icon: Scales,
    startingPoints: [
      "Evidence-Based Policy Making",
      "Digital Democracy",
      "Transparent Governance",
      "Scientific Advisory Systems",
    ],
    relatedLink: {
      text: "Explore Hooked0nPolitics",
      href: "/hooked0npolitics",
    },
  },
  {
    id: "health",
    title: "Health & Wellbeing",
    description:
      "Advancing healthcare accessibility and promoting holistic wellness through technology.",
    Icon: Heart,
    startingPoints: [
      "AI-Powered Healthcare",
      "Preventive Medicine",
      "Mental Health Support",
      "Universal Healthcare Access",
    ],
    relatedLink: { text: "Explore Hooked0nLife", href: "/hooked0nlife" },
  },
  {
    id: "nature-living",
    title: "Natural Integration",
    description:
      "Creating sustainable living spaces that harmoniously blend with nature and promote independence.",
    Icon: Tree,
    startingPoints: [
      "Eco-Housing Solutions",
      "Self-Sufficient Communities",
      "Urban Farming Integration",
      "Renewable Living Systems",
    ],
  },
  {
    id: "energy-revolution",
    title: "Energy Revolution",
    description:
      "Transforming global energy systems through renewable sources and innovative storage solutions.",
    Icon: Lightning,
    startingPoints: [
      "Solar Infrastructure",
      "Wind Power Networks",
      "Energy Storage Tech",
      "Smart Grid Systems",
    ],
  },
  {
    id: "food-innovation",
    title: "Food Innovation",
    description:
      "Revolutionizing food production and distribution to ensure sustainable, healthy nutrition for all.",
    Icon: Carrot,
    startingPoints: [
      "Vertical Farming",
      "Lab-Grown Proteins",
      "Smart Distribution",
      "Zero Waste Systems",
    ],
  },
  {
    id: "ocean-preservation",
    title: "Ocean Preservation",
    description:
      "Protecting and restoring ocean ecosystems through technology and innovation.",
    Icon: Fish,
    startingPoints: [
      "Plastic Cleanup Tech",
      "Marine Protection",
      "Sustainable Fishing",
      "Coral Restoration",
    ],
  },
  {
    id: "space-sustainability",
    title: "Space Sustainability",
    description:
      "Developing sustainable space exploration and utilizing space technology for Earth's benefit.",
    Icon: Rocket,
    startingPoints: [
      "Debris Cleanup",
      "Green Propulsion",
      "Space Solar Power",
      "Earth Monitoring",
    ],
  },
];

export default function WorldChange() {
  return (
    <PageShell
      title="Change the World for the Better"
      intro="Exploring ways to make a positive impact through technology and innovation"
    >
      <ul className="grid gap-5 md:grid-cols-2">
        {INITIATIVES.map(({ id, title, description, Icon, startingPoints, relatedLink }) => (
          <li
            key={id}
            id={id}
            className="flex scroll-mt-24 flex-col rounded-xl border border-edge bg-panel p-6 sm:p-8"
          >
            <div className="flex items-center gap-4">
              <Icon aria-hidden size={36} className="shrink-0 text-spring" />
              <h2 className="font-display text-2xl font-bold text-cream sm:text-3xl">{title}</h2>
            </div>
            <p className="mt-4 max-w-[55ch] text-lg leading-relaxed">{description}</p>
            <h3 className="mt-6 font-semibold text-cream">Starting points</h3>
            <ul className="mt-3 grid gap-x-6 gap-y-2 sm:grid-cols-2">
              {startingPoints.map((point) => (
                <li key={point} className="border-l-2 border-greeny pl-3">
                  {point}
                </li>
              ))}
            </ul>
            {relatedLink && (
              <div className="mt-auto pt-8">
                <Link href={relatedLink.href} className={buttonClass("outline")}>
                  {relatedLink.text}
                </Link>
              </div>
            )}
          </li>
        ))}
      </ul>
    </PageShell>
  );
}
