plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kmp.library)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.compose)
}

kotlin {
    android {
        namespace = "tech.hookin.hookintech.app"
        compileSdk {
            version = release(libs.versions.androidCompileSdk.get().toInt()) {
                minorApiLevel = libs.versions.androidCompileSdkMinor.get().toInt()
            }
        }
        minSdk = libs.versions.androidMinSdk.get().toInt()
        androidResources { enable = true }
    }
    listOf(iosArm64(), iosSimulatorArm64()).forEach {
        it.binaries.framework {
            baseName = "ComposeApp"
            isStatic = true
        }
    }

    sourceSets {
        commonMain.dependencies {
            api(project(":shared"))
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.ui)
            implementation(libs.compose.resources)
            implementation(libs.navigation.compose)
            implementation(libs.coroutines.core)
        }
        androidMain.dependencies {
            implementation(libs.media3.exoplayer)
            implementation(libs.androidx.activity.compose)
        }
    }
}

// The app shows the website's pictures and videos. Those that it does not use stay out.
val collectResources = tasks.register<Sync>("collectResources") {
    into(layout.buildDirectory.dir("collectedResources"))
    from("../web/src/jsMain/resources") {
        include(
            "images/HookInTechImageWithoutText.png",
            "images/lab/**",
            "images/points/**",
            "images/visions/*.webp",
            "images/vr/hall.webp",
            "videos/*.mp4",
            "videos/*.webp",
        )
        // Too large for a phone, except for those that fill it.
        val large = setOf("coal-large.webp", "energy-revolution-large.webp", "story-large.webp")
        exclude("images/visions/earth.webp")
        exclude { it.path.startsWith("images/visions/") && it.name.endsWith("-large.webp") && it.name !in large }
        into("files")
    }
    from("src/commonMain/pictures") { into("files/images") }
    from("src/commonMain/fonts") { into("font") }
}

compose.resources {
    packageOfResClass = "tech.hookin.hookintech.app.resources"
    customDirectory("commonMain", layout.dir(collectResources.map { it.destinationDir }))
}
