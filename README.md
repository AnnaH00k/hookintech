<img src="web/src/jsMain/resources/images/HookInTechImage.png" alt="HookInTech Banner" width="400"/>

> Where ideas take root and grow into apps, websites and virtual worlds.

![Contributors](https://img.shields.io/github/contributors/AnnaH00k/hookintech?style=flat-square&color=teal)
![Repo Size](https://img.shields.io/github/repo-size/AnnaH00k/hookintech?style=flat-square&color=gray)
[![Live Site](https://img.shields.io/badge/Live%20Site-Visit%20Now-brightgreen)](https://hookintech.com/)
![GitHub stars](https://img.shields.io/github/stars/AnnaH00k/hookintech)
![Last commit](https://img.shields.io/github/last-commit/AnnaH00k/hookintech)
![GitHub Pages](https://img.shields.io/badge/Hosted%20on-GitHub%20Pages-black)
![Powered by 🍵🐱](https://img.shields.io/badge/Powered%20by-🍵%20%26%20🐱-blue)

# HookInTech

The HookInTech website and its apps for Android and iPhone, all in Kotlin.

- **Live:** [hookintech.com](https://hookintech.com/)
- **World Change:** [hookintech.com/worldChange](https://hookintech.com/worldChange)

## Structure

| Folder | Contents |
|---|---|
| `shared/` | What all platforms have in common: texts, links, icons, and the 3D scenes |
| `web/` | The website: Compose HTML and Tailwind CSS |
| `composeApp/` | The screens of the apps: Compose Multiplatform |
| `androidApp/` | Starts the app on Android |
| `iosApp/` | Starts the app on iPhone and iPad |
| `scripts/` | Records the preview videos of the projects |
| `oldFiles/` | Archive |

Texts and links are in `shared/src/commonMain/kotlin/tech/hookin/hookintech/content`. A change there
shows up on the website and in both apps. Pictures and videos are in `web/src/jsMain/resources`; the
apps take theirs from there too.

## Working on it

Open this folder in [Android Studio](https://developer.android.com/studio).

| To run | Do this |
|---|---|
| Website | `./gradlew :web:jsBrowserDevelopmentRun`, which opens it in the browser |
| Android app | Choose `androidApp` at the top and press Run |
| iPhone app | On a Mac with a Java 21 JDK, open `iosApp/iosApp.xcodeproj` in Xcode, choose your team under *Signing & Capabilities*, and press Run |
| Tests | `./gradlew :shared:testAndroidHostTest :web:jsBrowserTest` |

In the Windows command prompt, write `gradlew` instead of `./gradlew`.

If Gradle finds no Java, set `JAVA_HOME` to the folder `jbr` of Android Studio.

## Publishing

A push to `main` publishes the website through GitHub Pages. Every push also checks that both apps
can be built. To see the finished website before that:

```bash
./gradlew :web:jsBrowserDistribution
node web/prerender.mjs
```

The result is in `web/build/site`. The second command saves every page as finished HTML for search
engines. It needs Chrome and Node.js 20.11 or newer.
