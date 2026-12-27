import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    kotlin("jvm") version "2.2.21"
    id("org.jetbrains.kotlin.plugin.compose") version "2.2.21"
    id("org.jetbrains.compose") version "1.9.3"
}

group = "com.mustafaajami.tasaly"
version = "1.1.0"

kotlin {
    jvmToolchain(21)
}

val syncSharedSources by tasks.registering(Sync::class) {
    from("../app/src/main/java") {
        exclude(
            "com/mustafaajami/tasaly/MainActivity.kt",
            "com/mustafaajami/tasaly/hub/HubScreen.kt",
            "com/mustafaajami/tasaly/games/flagsquiz/FlagsQuizScreen.kt",
            "com/mustafaajami/tasaly/games/lettershooter/LetterShooterScreen.kt",
            "com/mustafaajami/tasaly/games/lettershooter/ArabicAudioEngine.kt"
        )
    }
    into(layout.buildDirectory.dir("generated/shared-src"))
}

sourceSets {
    main {
        kotlin {
            srcDir(syncSharedSources)
        }
        resources {
            srcDir("assets")
        }
    }
}

dependencies {
    implementation(compose.desktop.currentOs)
    implementation(compose.material3)
    implementation(compose.materialIconsExtended)
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-swing:1.10.2")
}

compose.desktop {
    application {
        mainClass = "com.mustafaajami.tasaly.MainKt"
        nativeDistributions {
            targetFormats(TargetFormat.Exe)
            packageName = "Tasaly"
            packageVersion = "1.1.0"
            description = "تسالي — منصة الألعاب العربية الصغيرة"
            vendor = "Mustafa Ajami"
            modules("java.desktop", "java.prefs", "java.logging")
            windows {
                iconFile.set(project.file("assets/app.ico"))
            }
        }
    }
}
