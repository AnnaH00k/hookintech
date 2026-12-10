/** @type {import("tailwindcss").Config} */
module.exports = {
  // Globs need forward slashes, on Windows too.
  content: [`${__dirname.replaceAll("\\", "/")}/src/jsMain/**/*.{kt,html}`],
  theme: {
    extend: {
      colors: {
        background: "#0A1109",
        lighterBackground: "#1A2310",
        secondary: "#303830",
        text: "#cdcfcd",
        greeny: "#7C9838",
        fabMainBlue: "#141C3C",
        fabMainBeige: "#D1D3CA",
        bark: "#8E967E",
        cream: "#D7E0C5",
        moss: "#B5BFA0",
        spring: "#A9C25F",
        shimmer: "#90EE90",
        panel: "#141D0D",
        edge: "#2F3D1C",
      },
      fontFamily: {
        body: ["Inter", "sans-serif"],
        display: ["Bricolage Grotesque", "sans-serif"],
      },
    },
  },
};
