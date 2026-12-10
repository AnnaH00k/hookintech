import Link from "next/link";
import PageShell from "../components/PageShell";

interface Idea {
  name: string;
  description: string;
  target: string;
  link?: string;
}

const IDEAS: Idea[] = [
  {
    name: "FABapp",
    description:
      "Lern app für Fachangestellte für Bäderbetriebe",
    target: "Azubis, Meister, Ausbilder",
    link: "/fabapp",
  },
  {
    name: "Studyvation",
    description:
      "Plattform zum Teilen von Lernmaterialien, AusbildungsHelfer, Studiumsbegleiter (Fortsetzung der FabApp), Webseite und App für effektives Lernen mit Studienorganisation, Statistiken und virtuellen Lernräumen",
    target: "Lernende aller Altersgruppen",
    link: "/studyvation",
  },
  {
    name: "International Rights / Legal Framework",
    description:
      "A space to make sense of all the international rights, laws and treaties. Using AI to help people and companies navigate legal rights, norms, and definitions. Rights vary across countries, making it hard for global businesses to comply. https://www.legal-atlas.com/mapping-the-law.html ",
    target: "Einzelpersonen & Unternehmen",
  },
  {
    name: "Hookbook",
    description:
      "Schreib-App mit Statistik, Zielsetzung, Recherche-Organisation, To-Do-Liste und KI-Optimierung",
    target: "Autoren",
  },
  {
    name: "DesignatedDesigns",
    description: "Webseite mit Designvorlagen für CSS Frameworks",
    target: "Webdesigner",
  },
  {
    name: "SphereMarketer",
    description:
      "Marketing-Automatisierungstool für Social Media Plattformen",
    target: "Social Media Manager und Marketer",
  },
  {
    name: "MediMemo/ DocDiary",
    description: "Pflege-App für Arztberichte, Pläne, Termine und mehr",
    target: "Pflegekräfte und Angehörige",
  },
  {
    name: "VR/AR Mind Mapper",
    description:
      "Interaktive Lernumgebung mit VR/AR und Mind Mapping per Handtracking",
    target: "Schüler und Studenten",
  },
  {
    name: "Zukunftsblick",
    description:
      "Sachbuch/ geschichte über Politik, Motivation und Vertrauen in Wissenschaft und Logik",
    target: "Allgemein",
  },
  {
    name: "Strong female Animation Series",
    description: "Animationsserie über intelligente Frauen",
    target: "Allgemein (mit Fokus auf junge Mädchen)",
  },
  {
    name: "Video: 100h of making games",
    description: "How to make games from normal to vr games",
    target: "developers and people interested in making games",
  },
  {
    name: "Video: 100h of making music",
    description: "How to make music that you really like and how to sell it",
    target: "People interested in making money & music",
  },
  {
    name: "Videos on development ",
    description:
      "How to add a backend to your website, Website & App in one with Nextjs ",
    target: "developers",
  },
];

/** A table on wide screens, a list of blocks on phones. */
export default function Ideas() {
  return (
    <PageShell title="Meine Ideen">
      <table className="block w-full text-left md:table">
        <thead className="sr-only md:not-sr-only md:table-header-group">
          <tr className="text-cream">
            <th scope="col" className="w-1/4 py-3 pr-6 font-semibold">App Name</th>
            <th scope="col" className="py-3 pr-6 font-semibold">Beschreibung</th>
            <th scope="col" className="w-1/4 py-3 font-semibold">Zielgruppe</th>
          </tr>
        </thead>
        <tbody className="block md:table-row-group">
          {IDEAS.map(({ name, description, target, link }) => (
            <tr key={name} className="block border-t border-edge py-5 align-top md:table-row md:py-0">
              <th scope="row" className="block text-lg font-semibold text-cream md:table-cell md:py-4 md:pr-6">
                {link ? (
                  <Link
                    href={link}
                    className="text-spring underline underline-offset-4 transition-colors hover:text-cream"
                  >
                    {name}
                  </Link>
                ) : (
                  name
                )}
              </th>
              <td className="block break-words pt-1 [overflow-wrap:anywhere] md:table-cell md:py-4 md:pr-6">
                {description}
              </td>
              <td className="block pt-2 text-bark md:table-cell md:py-4">{target}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </PageShell>
  );
}
