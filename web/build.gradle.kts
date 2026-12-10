plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.compose)
}

kotlin {
    js {
        browser {
            commonWebpackConfig {
                outputFileName = "web.js"
            }
            testTask {
                useKarma { useChromeHeadless() }
            }
        }
        binaries.executable()
        compilerOptions {
            target = "es2015"
        }
    }
    sourceSets {
        jsMain.dependencies {
            implementation(project(":shared"))
            implementation(libs.compose.runtime)
            implementation(libs.compose.html)
            implementation(libs.coroutines.core)
            implementation(devNpm("tailwindcss", libs.versions.tailwind.get()))
            implementation(devNpm("postcss", "8.5.6"))
            implementation(devNpm("postcss-loader", "8.1.1"))
            implementation(devNpm("css-loader", "7.1.2"))
            implementation(devNpm("mini-css-extract-plugin", "2.9.2"))
            implementation(devNpm("autoprefixer", "10.4.21"))
            implementation(devNpm("cssnano", "7.0.7"))
            implementation(devNpm("terser-webpack-plugin", "5.3.14"))
        }
        jsTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}

// The styles contain the Tailwind classes that the Kotlin files name.
tasks.matching { it.name.endsWith("Webpack") }.configureEach {
    inputs.files(fileTree("src/jsMain") { include("**/*.kt", "styles/**") }, "tailwind.config.js")
}

// Notes for debuggers, which would make the script larger.
composeCompiler {
    includeSourceInformation = false
    includeTraceMarkers = false
}
