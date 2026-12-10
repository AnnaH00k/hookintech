import Link from "next/link";
import { ReactNode } from "react";

const STYLES = {
  primary: "bg-[#D7E0C5] text-[#0A1109] hover:bg-white",
  outline: "border border-[#7C9838] text-[#D7E0C5] hover:bg-[#1A2310]",
};

export const buttonClass = (variant: keyof typeof STYLES) =>
  `inline-flex min-h-12 items-center justify-center rounded-full px-6 text-base font-semibold transition-colors focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-4 focus-visible:outline-[#D7E0C5] ${STYLES[variant]}`;

export default function ButtonLink({
  href,
  variant = "outline",
  children,
}: {
  href: string;
  variant?: keyof typeof STYLES;
  children: ReactNode;
}) {
  const isExternal = href.startsWith("http");
  return (
    <Link
      href={href}
      className={buttonClass(variant)}
      {...(isExternal && { target: "_blank", rel: "noopener" })}
    >
      {children}
    </Link>
  );
}
