"use client";

import Link from "next/link";
import Image from "next/image";
import { usePathname } from "next/navigation";
import { COMPANY } from "@/data/company";
import SectionLink from "../SectionLink";

const PAGES = [
  { href: "/worldChange", title: "World Change" },
  { href: "/blogPosts", title: "Blog" },
];

const LINK =
  "whitespace-nowrap rounded px-1.5 py-3 text-[0.8125rem] font-medium text-moss transition-colors hover:text-cream focus-visible:outline focus-visible:outline-2 focus-visible:outline-cream aria-[current]:text-spring sm:px-2 sm:text-base";

export default function Header() {
  const pathname = usePathname();

  return (
    <header className="fixed inset-x-0 top-0 z-50 bg-background/80 backdrop-blur-md">
      <div className="mx-auto flex h-16 max-w-7xl items-center justify-between gap-3 px-3 sm:px-6">
        <Link href="/" className="relative h-11 w-14 shrink-0 sm:w-20">
          <Image
            src="/images/HookInTechImageWithoutText.png"
            alt={`${COMPANY.name} home`}
            fill
            sizes="80px"
            className="object-contain"
            priority
          />
        </Link>
        <nav aria-label="Main" className="flex gap-1 sm:gap-4">
          <SectionLink id="projects" className={LINK}>
            Projects
          </SectionLink>
          <SectionLink id="team" className={LINK}>
            Team
          </SectionLink>
          {PAGES.map(({ href, title }) => (
            <Link
              key={href}
              href={href}
              aria-current={pathname === href ? "page" : undefined}
              className={LINK}
            >
              {title}
            </Link>
          ))}
        </nav>
      </div>
      <div aria-hidden className="h-px bg-edge" />
    </header>
  );
}
