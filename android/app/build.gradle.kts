import java.util.Properties


val appVersionName = rootProject.extra["appVersionName"] as String
val appVersionCode = rootProject.extra["appVersionCode"] as Int

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.aboutLibraries)
    id("kotlin-parcelize")
}

val localPropsFile = file(System.getProperty("user.home") + "/.onepods/signing.properties")
val props = Properties().apply {
    if (localPropsFile.exists()) {
        load(localPropsFile.inputStream())
    }
}

val releaseSigningAvailable = listOf(
    "RELEASE_STORE_FILE",
    "RELEASE_STORE_PASSWORD",
    "RELEASE_KEY_ALIAS",
    "RELEASE_KEY_PASSWORD"
).all { props[it]?.toString()?.isNotBlank() == true }

kotlin {
    compilerOptions {
        optIn.add(
            "androidx.compose.material3.ExperimentalMaterial3ExpressiveApi"
        )
    }
}

abstract class LegalAssets : DefaultTask() {
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.NAME_ONLY)
    abstract val notices: ConfigurableFileCollection

    @get:OutputDirectory
    abstract val outputDir: DirectoryProperty

    @TaskAction
    fun prepare() {
        val licenses = outputDir.get().dir("licenses").asFile
        licenses.mkdirs()
        notices.forEach { it.copyTo(licenses.resolve(it.name), overwrite = true) }
    }
}

val legalAssets = tasks.register<LegalAssets>("prepareLegalAssets") {
    notices.from(rootProject.file("../LICENSE"), rootProject.file("../NOTICE.md"))
    outputDir.set(layout.buildDirectory.dir("generated/legalAssets"))
}

androidComponents.onVariants { variant ->
    variant.sources.assets?.addGeneratedSourceDirectory(legalAssets, LegalAssets::outputDir)
}

android {
    signingConfigs {
        if (releaseSigningAvailable) {
            create("release") {
                storeFile = file(props["RELEASE_STORE_FILE"] as String)
                storePassword = props["RELEASE_STORE_PASSWORD"] as String
                keyAlias = props["RELEASE_KEY_ALIAS"] as String
                keyPassword = props["RELEASE_KEY_PASSWORD"] as String
            }
        }
    }
    namespace = "app.onepods.companion"
    compileSdk = 37

    defaultConfig {
        applicationId = "app.onepods.companion"
        minSdk = 33
        targetSdk = 37
        versionCode = appVersionCode
        versionName = appVersionName
    }
    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro"
            )
            externalNativeBuild {
                cmake {
                    arguments += "-DCMAKE_BUILD_TYPE=Release"
                }
            }
            if (releaseSigningAvailable) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
        debug {
            versionNameSuffix = "-debug"
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
    buildFeatures {
        compose = true
        viewBinding = true
        buildConfig = true
    }
    androidResources {
        generateLocaleConfig = true
    }
    externalNativeBuild {
        cmake {
            path = file("src/main/cpp/CMakeLists.txt")
            version = "3.22.1"
        }
    }

    ndkVersion = "28.0.13004108"

}

dependencies {
    testImplementation("junit:junit:4.13.2")
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.accompanist.permissions)
    implementation(libs.androidx.compose.ui.text.google.fonts)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.process)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.annotations)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.haze)
    implementation(libs.haze.materials)
    implementation(libs.androidx.dynamicanimation)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.material.icons.core)
    debugImplementation(libs.androidx.compose.ui.tooling)
    implementation(libs.androidx.compose.foundation.layout)
    implementation(libs.aboutlibraries)
    implementation(libs.aboutlibraries.compose.m3)
    implementation(libs.backdrop)
    compileOnly(libs.libxposed.api)
    implementation(libs.libxposed.service)
    implementation(libs.androidx.navigation3.ui)
    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)
    implementation(libs.androidx.navigationevent)
}

aboutLibraries {
    export {
        prettyPrint = true
        excludeFields = listOf("generated")
        outputFile = file("src/main/res/raw/aboutlibraries.json")
    }
}

val releaseSource = tasks.register<Zip>("releaseSource") {
    archiveFileName.set("OnePods-$appVersionName-source.zip")
    destinationDirectory.set(layout.buildDirectory.dir("outputs/source"))
    from(rootProject.file("..")) {
        include("LICENSE", "NOTICE.md", "README.md", "CONTRIBUTING.md", "CHANGELOG.md",
            "PRIVACY.md", "SECURITY.md", "tools/*.py", "docs/dependencies.json",
            "android/*.gradle.kts", "android/gradle.properties", "android/version.properties",
            "android/gradlew*", "android/gradle/**", "android/buildSrc/build.gradle.kts",
            "android/buildSrc/src/**", "android/app/build.gradle.kts",
            "android/app/proguard-rules.pro", "android/app/src/**")
        filesMatching("android/gradlew") { permissions { unix("755") } }
        exclude("**/.DS_Store", "**/*.keystore", "**/*.jks", "**/*.key", "**/signing.properties", "**/local.properties")
    }
}

tasks.register<Copy>("collectReleaseArtifacts") {
    from(releaseSource)
    dependsOn("assembleRelease", "bundleRelease")
    into(rootProject.file("../artifacts/release"))
    from(layout.buildDirectory.dir("outputs/apk/release")) {
        include("*.apk")
        rename("app-release(.*)", "OnePods-$appVersionName$1")
    }
    from(layout.buildDirectory.dir("outputs/bundle/release")) {
        include("*.aab")
        rename("app-release(.*)", "OnePods-$appVersionName$1")
    }
}
