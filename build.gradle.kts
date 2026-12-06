plugins {
    id("com.android.application") version "8.10.1" apply false
    id("org.jetbrains.kotlin.android") version "2.1.20" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.1.20" apply false
}

// Keep Gradle build outputs outside OneDrive to prevent file-sync locks
val externalBuildRoot = file("${System.getProperty("java.io.tmpdir")}/ampwgen-android-build")
allprojects {
    layout.buildDirectory.set(file("$externalBuildRoot/${project.name}"))
}
