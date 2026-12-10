import Link from "next/link";
import {
  Envelope,
  InstagramLogo,
  LinkedinLogo,
  GithubLogo,
  TiktokLogo,
  YoutubeLogo,
} from "@phosphor-icons/react/dist/ssr";
import SectionLink from "./SectionLink";
import { COMPANY } from "@/data/company";

const CONTACTS = [
  { label: "Email", href: `mailto:${COMPANY.email}`, Icon: Envelope },
  {
    label: "Instagram",
    href: "https://www.instagram.com/hookintech/?utm_source=ig_web_button_share_sheet",
    Icon: InstagramLogo,
  },
  { label: "GitHub", href: "https://github.com/AnnaH00k", Icon: GithubLogo },
  {
    label: "LinkedIn",
    href: "https://www.linkedin.com/in/anna-h%C3%B6%C3%B6k-177931230/",
    Icon: LinkedinLogo,
  },
  {
    label: "TikTok",
    href: "https://www.tiktok.com/@hookintech?_t=ZN-8w3D15JSP14&_r=1",
    Icon: TiktokLogo,
  },
  { label: "YouTube", href: "https://www.youtube.com/@hookintech", Icon: YoutubeLogo },
];

const PAGES = [
  { href: "/worldChange", title: "World Change" },
  { href: "/blogPosts", title: "Blog" },
  { href: "/hookbook", title: "Hookbook" },
  { href: "/externalProjects", title: "External Projects" },
  { href: "/openSource", title: "Open Source" },
  { href: "/ideas", title: "Ideas" },
  { href: "/pageOverview", title: "All pages" },
  { href: "/datasecurity", title: "Datasecurity" },
];

export default function Footer() {
  return (
    <footer className="relative z-10 w-full bg-background">
      <div aria-hidden className="trace-line" />
      <div className="mx-auto grid max-w-7xl gap-10 px-6 py-14 md:grid-cols-[auto_1fr] md:gap-20">
        <div>
          <h2 className="font-display text-3xl font-bold text-cream">Contact us</h2>
          <ul className="mt-4 flex flex-wrap gap-1">
            {CONTACTS.map(({ label, href, Icon }) => (
              <li key={label}>
                <a
                  href={href}
                  target="_blank"
                  rel="noopener"
                  aria-label={label}
                  className="block p-2 text-bark transition-colors hover:text-cream focus-visible:outline focus-visible:outline-2 focus-visible:outline-cream"
                >
                  <Icon size={30} weight="fill" />
                </a>
              </li>
            ))}
          </ul>
        </div>
        <nav aria-label="Pages">
          <ul className="grid grid-cols-2 gap-x-8 sm:grid-cols-3">
            <li>
              <SectionLink
                id="team"
                className="inline-block py-2 text-moss transition-colors hover:text-cream"
              >
                Team
              </SectionLink>
            </li>
            {PAGES.map(({ href, title }) => (
              <li key={href}>
                <Link
                  href={href}
                  className="inline-block py-2 text-moss transition-colors hover:text-cream"
                >
                  {title}
                </Link>
              </li>
            ))}
          </ul>
        </nav>
      </div>
    </footer>
  );
}
