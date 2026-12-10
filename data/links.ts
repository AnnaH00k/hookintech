export interface LinkCard {
  title: string;
  description: string;
  href: string;
}

/** Projects without a preview. The ones with a preview are in previews.ts. */
export const PROJECT_LINKS: LinkCard[] = [
  {
    title: "Photography",
    description: "Some of my shots for sale on 500px",
    href: "https://500px.com/p/annah00k",
  },
  {
    title: "FAB App",
    description: "Learning app for German vocational training programs",
    href: "https://fabapp.jimdosite.com/",
  },
  {
    title: "Instagram",
    description: "Where I post my coding challenges",
    href: "https://www.instagram.com/hookintech/",
  },
  {
    title: "Amazon Storefront",
    description: "My Setup",
    href: "https://www.amazon.de/shop/hooked0ntech/list/XEYKC4SP7AYA?ref_=cm_sw_r_cp_ud_aipsflist_aipsfhooked0ntech_1ARB010TPA22B9J44HB7",
  },
];

export const FEATURED_LINKS: LinkCard[] = [
  { title: "Blog Posts", description: "Latest thoughts and insights", href: "/blogPosts" },
  { title: "Hookbook", description: "Writing Tool Idea", href: "/hookbook" },
  { title: "World Change", description: "Making a difference", href: "/worldChange" },
  {
    title: "External Projects",
    description: "Work beyond the site",
    href: "https://github.com/AnnaH00k",
  },
];
