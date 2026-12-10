import { PREVIEWS, type Preview } from "./previews";

export interface ExternalLink {
  label: string;
  href: string;
}

export interface Showcase {
  id: string;
  name: string;
  headline: string;
  story: string;
  facts: string[];
  links: ExternalLink[];
  preview: Preview;
}

export const AZUBIOTHEK: Showcase = {
  id: "azubiothek",
  name: "Azubiothek",
  headline: "A library for every apprenticeship.",
  story:
    "Germany recognises 324 training occupations, from pool attendant to car mechatronics. Azubiothek gives each one its own learning app. They all share one core, so one improvement reaches every app.",
  facts: [
    "324 apps from one Kotlin Multiplatform codebase, for Android and iPhone",
    "FABapp, for pool attendants, is the first with verified content. The others are in progress.",
  ],
  links: [
    { label: "Visit azubiothek.app", href: "https://azubiothek.app" },
    {
      label: "FABapp on Google Play",
      href: "https://play.google.com/store/apps/details?id=tech.hookin.fabapp",
    },
  ],
  preview: PREVIEWS.azubiothek,
};

export const CHALLENGOR: Showcase = {
  id: "challengor",
  name: "Challengor",
  headline: "Take on a challenge. Stick with it.",
  story:
    "Big goals get lost between busy days. Challengor breaks them into daily check-ins, streaks, a focus timer and a photo diary, so you can look back and see how far you came.",
  facts: [
    "One codebase for Android, iPhone, desktop and web",
    "Try the real app with demo data. Tick something off, nothing is saved.",
  ],
  links: [
    { label: "Visit challengor.app", href: "https://challengor.app" },
    { label: "Try the demo", href: "https://challengor.app/app/?demo" },
    {
      label: "Google Play",
      href: "https://play.google.com/store/apps/details?id=tech.hookin.challengor",
    },
    { label: "App Store", href: "https://apps.apple.com/app/id6841293252" },
  ],
  preview: PREVIEWS.challengor,
};

export const FABAPP: Showcase = {
  id: "fabapp",
  name: "FABapp",
  headline: "Ready for the pool attendant exam.",
  story:
    "Pool attendants in Germany train for a final exam in four subjects. FABapp has question sets for all of them. Answer in your own words or pick from a list, then check the solution and its sources.",
  facts: [
    "Covers rescue and swimming, pool operations, pool technology, and economics and social studies",
    "Make your own question sets and share them",
  ],
  links: [
    { label: "Visit the FABapp website", href: PREVIEWS.fabapp.url },
    {
      label: "Google Play",
      href: "https://play.google.com/store/apps/details?id=tech.hookin.fabapp",
    },
    { label: "App Store", href: "https://apps.apple.com/us/app/fabapp/id6759299495" },
  ],
  preview: PREVIEWS.fabapp,
};

/** A project without a story of its own yet. */
const simple = (id: string, preview: Preview): Showcase => ({
  id,
  name: preview.name,
  headline: preview.description,
  story: "",
  facts: [],
  links: [{ label: `Visit ${preview.name}`, href: preview.url }],
  preview,
});

/** Everything on the project wall of the home page. */
export const PROJECTS: Showcase[] = [
  AZUBIOTHEK,
  CHALLENGOR,
  FABAPP,
  simple("co2-zone", PREVIEWS.co2Zone),
  simple("counting-site", PREVIEWS.countingSite),
];

export const VR_LIBRARY = {
  id: "vr-library",
  name: "VR Library",
  description:
    "An experiment in Unreal Engine: a reading room you enter with a headset and walk through with your bare hands. Behind a door waits the focus room, a desk where up to six screens show your real Windows desktop live.",
  image: { src: "/images/vr/hall.webp", alt: "The library hall seen from the gallery" },
};

/** Square photos from the lab. */
export const LAB_PHOTOS = [
  {
    src: "/images/lab/maddox-laptop.webp",
    alt: "Maddox, a black and white cat, asleep next to a laptop and a script",
  },
  {
    src: "/images/lab/rocko-desk.webp",
    alt: "Rocko, a black cat, lying on a lap in front of the keyboard",
  },
  {
    src: "/images/lab/teddy-play.webp",
    alt: "Teddy, a tabby cat, on the floor biting the string of a cat toy",
  },
  {
    src: "/images/lab/nap.webp",
    alt: "Anna and Rocko asleep next to a laptop and a pile of textbooks",
  },
];
