"use client";

import { Alien, Globe } from "@phosphor-icons/react/dist/ssr";
import Link from "next/link";
import { useEffect } from "react";
import Card, { CardTitle } from "../components/Card";
import SectionLink from "../components/SectionLink";
import PageShell from "../components/PageShell";

const PAGES = [
  { href: "/selfEmployment", title: "Self Employment" },
  { href: "/openSource", title: "Open Source" },
  { href: "/externalProjects", title: "External Projects" },
  {
    href: "https://analytics.google.com/analytics/web/?authuser=0#/p451197916/reports/intelligenthome",
    title: "Website Statistics",
  },
  { href: "/unrealisticPlans", title: "Unrealistic Plans" },
] as const;

const VINE_COUNT = 22;

const ROUND_LINK =
  "rounded-full border border-edge bg-panel p-4 text-cream transition-colors hover:border-greeny hover:bg-lighterBackground focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-4 focus-visible:outline-cream";

const VineBackground = () => (
  <div aria-hidden className="fixed inset-0 -z-10">
    {Array.from({ length: VINE_COUNT }, (_, i) => (
      <div key={i} className={`vine vine-${i + 1}`} />
    ))}
  </div>
);

export default function Start() {
  useEffect(() => {
    const handleMouseMove = (e: MouseEvent) => {
      const mouseX = e.clientX;
      const mouseY = e.clientY;
      const vines = document.querySelectorAll(".vine");

      vines.forEach((vine) => {
        const vineElement = vine as HTMLElement;
        const vineRect = vineElement.getBoundingClientRect();
        const vineX = vineRect.left + vineRect.width / 2;
        const vineY = vineRect.top + vineRect.height / 2;

        const distanceX = mouseX - vineX;
        const distanceY = mouseY - vineY;
        const distance = Math.sqrt(
          distanceX * distanceX + distanceY * distanceY
        );

        const maxDistance = 150;
        const pushStrength = 200;

        const isEvenVine =
          Number(vineElement.className.split("-")[1]) % 2 === 0;

        if (distance < maxDistance) {
          const strength = (1 - distance / maxDistance) * pushStrength;
          const moveX = (distanceX / distance) * -strength;
          const moveY = (distanceY / distance) * -strength;
          const extraPushX = vineX < window.innerWidth / 2 ? -50 : 50;

          vineElement.style.setProperty("--moveX", `${moveX + extraPushX}px`);
          vineElement.style.setProperty("--moveY", `${moveY}px`);
          vineElement.style.setProperty(
            "--rotation",
            `${(moveX / maxDistance) * 15}deg`
          );
          vineElement.style.transform = `
            translate3d(var(--moveX), var(--moveY), 0)
            ${isEvenVine ? "scaleX(-1)" : ""}
            rotate(var(--rotation))
          `;
          vineElement.style.opacity = "0.9";
          vineElement.style.filter = "brightness(1.2)";
        } else {
          vineElement.style.removeProperty("--moveX");
          vineElement.style.removeProperty("--moveY");
          vineElement.style.removeProperty("--rotation");
          vineElement.style.transform = isEvenVine ? "scaleX(-1)" : "";
          vineElement.style.opacity = "0.5";
          vineElement.style.filter = "brightness(1)";
        }
      });
    };

    window.addEventListener("mousemove", handleMouseMove);
    return () => window.removeEventListener("mousemove", handleMouseMove);
  }, []);

  return (
    <PageShell title="2025">
      <VineBackground />
      <div className="mb-8 flex gap-3">
        <Link href="/pageOverview" aria-label="All pages" className={ROUND_LINK}>
          <Globe size={32} />
        </Link>
        <SectionLink id="team" aria-label="Team" className={ROUND_LINK}>
          <Alien size={32} />
        </SectionLink>
      </div>
      <nav aria-label="Start">
        <ul className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
          {PAGES.map(({ href, title }) => (
            <li key={href}>
              <Card href={href}>
                <CardTitle>{title}</CardTitle>
              </Card>
            </li>
          ))}
        </ul>
      </nav>
    </PageShell>
  );
}
