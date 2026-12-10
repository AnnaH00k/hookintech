import { COMPANY } from "@/data/company";
import PageShell from "../components/PageShell";
import { buttonClass } from "../components/landing/ButtonLink";

const SECTIONS = [
  {
    title: "Privacy Policy",
    text: `This Privacy Policy describes how ${COMPANY.name} collects, uses, and protects the personal information you provide when visiting our website.`,
  },
  {
    title: "What information do we collect?",
    text: "When you visit our website, we may collect certain information automatically, including your IP address, browser type, operating system, and browsing behavior. Aditionally if you choose to contact us or submit a form, we may collect your name, email address, and any other information you provide voluntarily.",
  },
  {
    title: "Use of Information",
    text: "The information we collect is used solely for internal purposes, such as website analytics, communication with visitors, and improving user experience. We do not sell or share your personal information with third parties for marketing purposes.",
  },
  {
    title: "Data Security",
    text: "We employ industry-standard security measures to safeguard your personal information, including encryption, firewalls, and secure servers. However, please note that no method of transmission over the internet or electronic storage is 100% secure.",
  },
  {
    title: "Cookies and Tracking",
    text: "We may use cookies and other tracking technologies to enhance your browsing experience and collect information about website traffic and usage. You can choose to disable cookies through your browser settings if you prefer not to be tracked.",
  },
  {
    title: "Third-party Services",
    text: "We may use third-party services, such as Google Analytics, to collect and analyze data about website traffic and usage. These services may have their own privacy policies and terms of service.",
  },
  {
    title: "User Rights",
    text: "You have the right to access, correct, or delete your personal information. If you have any questions or concerns about your data, please contact us using the information provided below.",
  },
  {
    title: "Legal Compliance",
    text: "We comply with applicable data protection laws and regulations, including the General Data Protection Regulation (GDPR) and the California Consumer Privacy Act (CCPA).",
  },
  {
    title: "Updates to Policy",
    text: "This Privacy Policy may be updated periodically to reflect changes in our practices. The last update was made on 30.03.2024.",
  },
  {
    title: "Contact Information",
    text: "If you have any questions or concerns about our privacy practices, please contact us at:",
  },
];

export default function Datasecurity() {
  return (
    <PageShell title="Datasecurity">
      <div className="max-w-[70ch] space-y-10">
        {SECTIONS.map(({ title, text }) => (
          <section key={title}>
            <h2 className="font-display text-2xl font-bold text-cream">{title}</h2>
            <p className="mt-3 text-lg leading-relaxed">{text}</p>
          </section>
        ))}
        <a href={`mailto:${COMPANY.email}`} target="_blank" rel="noopener" className={buttonClass("outline")}>
          Email: {COMPANY.email}
        </a>
      </div>
    </PageShell>
  );
}
