// Builds styles.css: Tailwind with the classes that the Kotlin files use, and our own styles.
;(function () {
  // Tests have no styles.
  if (!config.entry) return;
  const path = require("path");
  const MiniCssExtractPlugin = require("mini-css-extract-plugin");
  const web = path.resolve(__dirname, "../../../../web");

  config.entry.main.push(path.join(web, "src/jsMain/styles/styles.css"));
  config.module.rules.push({
    test: /\.css$/,
    use: [
      MiniCssExtractPlugin.loader,
      { loader: "css-loader", options: { url: false } },
      {
        loader: "postcss-loader",
        options: {
          postcssOptions: {
            config: false,
            plugins: [
              [require.resolve("tailwindcss"), { config: path.join(web, "tailwind.config.js") }],
              require.resolve("autoprefixer"),
              ...(config.mode === "production" ? [require.resolve("cssnano")] : []),
            ],
          },
        },
      },
    ],
  });
  config.plugins.push(new MiniCssExtractPlugin({ filename: "styles.css" }));

  // While developing, every address leads to the same page.
  if (config.devServer) config.devServer.historyApiFallback = true;
})();
