// Squeezes the script harder than usual.
;(function () {
  if (config.mode !== "production") return;
  const TerserPlugin = require("terser-webpack-plugin");
  config.optimization = config.optimization || {};
  config.optimization.minimizer = [
    new TerserPlugin({
      extractComments: false,
      terserOptions: { ecma: 2020, module: true, compress: { passes: 3, pure_getters: true, unsafe_arrows: true }, format: { comments: false } },
    }),
  ];
})();
