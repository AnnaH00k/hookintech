/** Pictures and videos come from scripts/record-previews.mjs. */
export interface Preview {
  name: string;
  description: string;
  url: string;
  /** Address shown in the browser frame. */
  address: string;
  /** File name in public/videos, without extension. */
  file: string;
}

const previews = {
  azubiothek: {
    name: "Azubiothek",
    description: "Learning apps for 324 apprenticeships",
    url: "https://azubiothek.app",
    address: "azubiothek.app",
    file: "azubiothek",
  },
  challengor: {
    name: "Challengor",
    description: "Challenge app for phone, desktop and web",
    url: "https://challengor.app",
    address: "challengor.app",
    file: "challengor",
  },
  fabapp: {
    name: "FABapp",
    description: "Learning app for pool attendants",
    url: "https://annah00k.github.io/fabapp-website/",
    address: "annah00k.github.io/fabapp-website",
    file: "fabapp",
  },
  co2Zone: {
    name: "CO2 Zone",
    description: "University project demo",
    url: "https://annah00k.github.io/co2-zone/en",
    address: "annah00k.github.io/co2-zone",
    file: "co2-zone",
  },
  countingSite: {
    name: "Counting Site",
    description: "Simple counter for work",
    url: "https://annah00k.github.io/CountingSite/",
    address: "annah00k.github.io/CountingSite",
    file: "counting-site",
  },
};

export const PREVIEWS: Record<keyof typeof previews, Preview> = previews;
