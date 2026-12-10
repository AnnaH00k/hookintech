import type { Metadata } from "next";
import { Bricolage_Grotesque, Inter } from "next/font/google";
import "./globals.css";
import { COMPANY } from "@/data/company";
import ClientLayout from "./components/clientLayout";
import ConsentBanner from "./components/consentBanner";
import '../public/fonts.css';


const inter = Inter({ subsets: ["latin"] });
const display = Bricolage_Grotesque({
  subsets: ["latin"],
  variable: "--font-display",
});

export const metadata: Metadata = {
  title: `${COMPANY.name} – apps, websites and virtual worlds`,
  description: `${COMPANY.tagline} Meet Azubiothek, Challengor and the four developers behind them.`,
};

export default function RootLayout({
  children,
}: Readonly<{
  children: React.ReactNode;
}>) {
  return (
    <html lang="en">
      <head>
        <script
          async
          src="https://www.googletagmanager.com/gtag/js?id=G-H9SD5NE89T"
        ></script>
        <script
          dangerouslySetInnerHTML={{
            __html: `
              window.dataLayer = window.dataLayer || [];
              function gtag(){dataLayer.push(arguments);}
              gtag('js', new Date());
              gtag('config', 'G-H9SD5NE89T');
            `,
          }}
        ></script>
        <script async src="https://pagead2.googlesyndication.com/pagead/js/adsbygoogle.js?client=ca-pub-8710642569603774"
     crossOrigin="anonymous"></script>
      </head>

      <body className={`${inter.className} ${display.variable}`}>
        <ConsentBanner />
        <ClientLayout>{children}</ClientLayout>
      </body>
    </html>
  );
}
