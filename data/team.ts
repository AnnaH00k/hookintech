export interface Stat {
  label: string;
  /** 0 to 10, or more to go past the end of the bar. */
  value: number;
}

export interface SpecialMove {
  name: string;
  description?: string;
}

export interface Developer {
  id: string;
  name: string;
  role: string;
  line: string;
  alt: string;
  /** Dark fur needs brighter particles. */
  isDark?: boolean;
  /** Soft contrasts need smaller particles. */
  isFine?: boolean;
  move: SpecialMove;
  stats: Stat[];
  /** Entries for the record below the character select. */
  record?: string[];
}

export const TEAM: Developer[] = [
  {
    id: "anna",
    name: "Anna Höök",
    role: "Lead Developer",
    line: "Builds apps, websites and virtual worlds. Fuelled by cheese and mate.",
    alt: "Portrait of Anna Höök made of particles",
    move: {
      name: "Sleeps Anywhere, Any Time",
    },
    stats: [
      { label: "Power napping", value: 10 },
      { label: "Cheese intake", value: 11 },
      { label: "Waking up", value: 1 },
    ],
  },
  {
    id: "maddox",
    isFine: true,
    name: "Maddox",
    role: "Senior Developer",
    line: "Professor and mentor.",
    alt: "Portrait of Maddox, a black and white cat looking past you, made of particles",
    move: {
      name: "Analysing Walls",
      description:
        "Unlocks the secrets of the universe by staring at the cellar wall. Will not say what they are.",
    },
    stats: [
      { label: "Cellar wall reviews", value: 10 },
      { label: "Mentoring", value: 10 },
      { label: "Faithfulness", value: 10 },
    ],
    record: [
      "Gets the most steps in by walking in and out of doors.",
      "Will play cards with you.",
      "Faithful ghost companion. Never misses a late shift.",
    ],
  },
  {
    id: "rocko",
    isDark: true,
    name: "Rocko",
    role: "Release Manager",
    line: "Always on time. With Rocko around, sleeping past 8 am is impossible.",
    alt: "Portrait of Rocko, a black cat in the middle of a yawn, made of particles",
    move: {
      name: "The Yawn",
      description: "Will do anything if food is involved.",
    },
    stats: [
      { label: "Calm", value: 10 },
      { label: "Volume", value: 9 },
      { label: "Punctuality", value: 10 },
    ],
    record: [
      "Wakes the whole team before 8 am. No exceptions.",
      "Keeps the release calendar warm by lying on it.",
      "Don't leave your snacks lying around. Rocko might eat them all.",
    ],
  },
  {
    id: "teddy",
    isDark: true,
    name: "Teddy",
    role: "Head of Ergonomics",
    line: "Eats stinky bugs for breakfast.",
    alt: "Portrait of Teddy, a tabby cat slouching like a person on a sofa, made of particles",
    move: {
      name: "The Slouch",
      description: "Sits down like a person. Nobody gets that seat back today.",
    },
    stats: [
      { label: "Comfort", value: 10 },
      { label: "Cable management", value: 1 },
      { label: "Posture", value: 0 },
    ],
    record: [
      "Fixes stinky bugs by eating them for breakfast.",
      "Sits on others during 3 am coding sessions.",
      "Found the charging cable and kept it.",
    ],
  },
];
