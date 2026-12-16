// Appli Windows : même logique que l'appli Android (module :core), interface Compose Desktop, lecteur mpv.
plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.compose.multiplatform)
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

// Même numéro de version que l'APK : une release = une version pour les deux.
val appVersion = Regex("versionName = \"([^\"]+)\"").find(rootProject.file("app/build.gradle.kts").readText())!!.groupValues[1]

dependencies {
    implementation(project(":core"))
    implementation(compose.desktop.windows_x64)
    implementation(compose.material3)
    implementation(libs.kotlinx.coroutines.swing)
    implementation(libs.jna.platform)
    implementation(libs.okhttp.doh)
    testImplementation(libs.junit)
}

compose.desktop.application {
    mainClass = "dev.mytv.desktop.MainKt"
    // Sobriété : petit tas, GC le plus économe, compilateur JIT léger (l'interface n'a pas besoin de plus).
    jvmArgs += listOf("-Xmx192m", "-XX:+UseSerialGC", "-XX:TieredStopAtLevel=1", "-Xss512k", "-Djna.encoding=UTF-8")
    nativeDistributions {
        packageName = "Zapo"
        // Installateur .msi : installation pour l'utilisateur seul (aucun droit administrateur),
        // raccourcis Bureau et menu Démarrer, désinstallation depuis les Paramètres Windows.
        targetFormats(org.jetbrains.compose.desktop.application.dsl.TargetFormat.Msi)
        description = "Lecteur IPTV"
        vendor = "Zapo"
        windows {
            iconFile.set(layout.projectDirectory.file("icon.ico"))
            perUserInstall = true
            menu = true
            menuGroup = "Zapo"
            shortcut = true
            dirChooser = false
            // Ne jamais changer : c'est ce qui permet à une nouvelle version de remplacer l'ancienne.
            upgradeUuid = "767c2218-5e99-4cb3-9971-d0d19af6a718"
        }
        packageVersion = appVersion
        // libmpv-2.dll (lecteur vidéo), copié localement dans desktop/resources/windows-x64/ (non versionné).
        appResourcesRootDir = layout.projectDirectory.dir("resources")
        modules("java.logging", "jdk.unsupported", "java.naming")
    }
}
