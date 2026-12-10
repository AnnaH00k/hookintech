"use client";

import { usePathname } from "next/navigation";
import { ReactNode } from "react";
import { getAssetPath } from "@/utils/pathUtils";

/** A link to a section of the home page. On GitHub Pages, Next's own link loses the # there. */
export default function SectionLink({
  id,
  className,
  children,
  ...rest
}: {
  id: string;
  className: string;
  children: ReactNode;
  "aria-label"?: string;
}) {
  const isHome = usePathname() === "/";
  return (
    <a href={isHome ? `#${id}` : getAssetPath(`/#${id}`)} className={className} {...rest}>
      {children}
    </a>
  );
}
