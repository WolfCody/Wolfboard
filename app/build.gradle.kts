/*
 * Copyright (C) 2022-2025 The FlorisBoard Contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.agp.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.plugin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.mikepenz.aboutlibraries)
}

val projectMinSdk: String by project
val projectTargetSdk: String by project
val projectCompileSdk: String by project
val projectVersionCode: String by project
val projectVersionName: String by project
val projectVersionNameSuffix = projectVersionName.substringAfter("-", "").let { suffix ->
    if (suffix.isNotEmpty()) {
        "-$suffix"
    } else {
        suffix
    }
}

// WolfBoard Stage 5: optional persistent signing key (see wolfboard/SIGNING.md).
// CI passes it in through GitHub Secrets as environment variables; a local build may put the
// same names into ~/.gradle/gradle.properties. The key itself never lives in the repository.
// If any required value is missing, Gradle keeps its defaults: a temporary debug key for the
// debug build and an unsigned release APK, exactly as before.
fun wolfSigningValue(name: String): String? =
    (System.getenv(name) ?: providers.gradleProperty(name).orNull)?.trim()?.takeIf { it.isNotEmpty() }

val wolfKeystoreFile: File? = wolfSigningValue("WOLFBOARD_KEYSTORE_FILE")?.let { file(it) }?.takeIf { it.isFile }
val wolfKeystorePassword: String? = wolfSigningValue("WOLFBOARD_KEYSTORE_PASSWORD")
val wolfKeyAlias: String? = wolfSigningValue("WOLFBOARD_KEY_ALIAS")
val wolfKeyPassword: String? = wolfSigningValue("WOLFBOARD_KEY_PASSWORD") ?: wolfKeystorePassword
val wolfSigningReady: Boolean = wolfKeystoreFile != null && wolfKeystorePassword != null && wolfKeyAlias != null

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_11)
        freeCompilerArgs.set(listOf(
            "-opt-in=kotlin.contracts.ExperimentalContracts",
            "-Xjvm-default=all-compatibility",
            "-Xwhen-guards",
        ))
    }
}

android {
    namespace = "dev.patrickgold.florisboard"
    compileSdk = projectCompileSdk.toInt()
    buildToolsVersion = tools.versions.buildTools.get()

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    ksp {
        arg("room.schemaLocation", "$projectDir/schemas")
        arg("room.incremental", "true")
        arg("room.expandProjection", "true")
    }

    defaultConfig {
        applicationId = "dev.patrickgold.florisboard"
        minSdk = projectMinSdk.toInt()
        targetSdk = projectTargetSdk.toInt()
        versionCode = projectVersionCode.toInt()
        versionName = projectVersionName.substringBefore("-")


        buildConfigField("String", "BUILD_COMMIT_HASH", "\"${getGitCommitHash().get()}\"")
        
        sourceSets {
            maybeCreate("main").apply {
                assets {
                    srcDirs("src/main/assets")
                }
                java {
                    srcDirs("src/main/kotlin")
                }
            }
        }
    }

    bundle {
        language {
            // We disable language split because WolfBoard does not use
            // runtime Google Play Service APIs and thus cannot dynamically
            // request to download the language resources for a specific locale.
            enableSplit = false
        }
    }

    buildFeatures {
        buildConfig = true
        compose = true
    }

    signingConfigs {
        if (wolfSigningReady) {
            create("wolfboard") {
                storeFile = wolfKeystoreFile
                storePassword = wolfKeystorePassword
                keyAlias = wolfKeyAlias
                keyPassword = wolfKeyPassword
            }
        }
    }

    buildTypes {
        named("debug") {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "${projectVersionNameSuffix}-debug+${getGitCommitHash(short = true).get()}"
            if (wolfSigningReady) signingConfig = signingConfigs.getByName("wolfboard")

            isDebuggable = true
            isJniDebuggable = false

            resValue("mipmap", "floris_app_icon", "@mipmap/ic_app_icon_debug")
            resValue("mipmap", "floris_app_icon_round", "@mipmap/ic_app_icon_debug_round")
            resValue("drawable", "floris_app_icon_foreground", "@drawable/ic_app_icon_debug_foreground")
            resValue("string", "floris_app_name", "WolfBoard Debug")
        }

        create("beta") {
            applicationIdSuffix = ".beta"
            versionNameSuffix = projectVersionNameSuffix
            if (wolfSigningReady) signingConfig = signingConfigs.getByName("wolfboard")

            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            isMinifyEnabled = true
            isShrinkResources = true

            resValue("mipmap", "floris_app_icon", "@mipmap/ic_app_icon_beta")
            resValue("mipmap", "floris_app_icon_round", "@mipmap/ic_app_icon_beta_round")
            resValue("drawable", "floris_app_icon_foreground", "@drawable/ic_app_icon_beta_foreground")
            resValue("string", "floris_app_name", "WolfBoard Beta")
        }

        named("release") {
            versionNameSuffix = projectVersionNameSuffix
            if (wolfSigningReady) signingConfig = signingConfigs.getByName("wolfboard")

            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            isMinifyEnabled = true
            isShrinkResources = true

            resValue("mipmap", "floris_app_icon", "@mipmap/ic_app_icon_stable")
            resValue("mipmap", "floris_app_icon_round", "@mipmap/ic_app_icon_stable_round")
            resValue("drawable", "floris_app_icon_foreground", "@drawable/ic_app_icon_stable_foreground")
            resValue("string", "floris_app_name", "@string/app_name")
        }

    }

    aboutLibraries {
        collect {
            configPath = file("src/main/config")
        }
    }

    lint {
        baseline = file("lint.xml")
    }

    testOptions {
        unitTests {
            isIncludeAndroidResources = true
        }
        unitTests.all {
            it.useJUnitPlatform()
        }
    }
}


// WolfBoard's bundled Chinese shape-based pack is intentionally reduced to the
// Simplified Chinese Zhengma table. The full upstream SQLite source is archived
// outside the APK assets; this task creates a compact runtime database.
val generatedWolfBoardAssetsDir = layout.buildDirectory.dir("generated/wolfboard-assets")
val generatedHanDatabase = generatedWolfBoardAssetsDir.map {
    it.file("ime/languagepack/org.florisboard.hanshapebasedbasicpack/han.sqlite3")
}
val sourceHanDatabase = rootProject.layout.projectDirectory.file(
    "wolfboard/reference/base-apk/han-full.sqlite3",
)
val pruneSimplifiedChineseHanDatabase = tasks.register<Exec>("pruneSimplifiedChineseHanDatabase") {
    val script = rootProject.layout.projectDirectory.file("utils/prune_han_dictionary.py")
    inputs.file(sourceHanDatabase)
    inputs.file(script)
    outputs.file(generatedHanDatabase)

    doFirst {
        generatedHanDatabase.get().asFile.parentFile.mkdirs()
    }

    commandLine(
        if (System.getProperty("os.name").lowercase().contains("windows")) "python" else "python3",
        script.asFile.absolutePath,
        sourceHanDatabase.asFile.absolutePath,
        generatedHanDatabase.get().asFile.absolutePath,
        "zhengma",
    )
}

android.sourceSets.getByName("main").assets.srcDir(generatedWolfBoardAssetsDir)
tasks.named("preBuild").configure { dependsOn(pruneSimplifiedChineseHanDatabase) }
tasks.configureEach {
    if (name.matches(Regex("merge.*Assets"))) {
        dependsOn(pruneSimplifiedChineseHanDatabase)
    }
}

tasks.withType<Test> {
    useJUnitPlatform()
}

dependencies {
    val composeBom = platform(libs.androidx.compose.bom)
    implementation(composeBom)
    // testImplementation(composeBom)
    // androidTestImplementation(composeBom)

    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.autofill)
    implementation(libs.androidx.collection.ktx)
    implementation(libs.androidx.compose.material.icons)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.runtime.livedata)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.emoji2)
    implementation(libs.androidx.emoji2.views)
    implementation(libs.androidx.exifinterface)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.profileinstaller)
    ksp(libs.androidx.room.compiler)
    implementation(libs.androidx.room.runtime)
    implementation(libs.cache4k)
    implementation(libs.kotlin.reflect)
    implementation(libs.kotlinx.coroutines)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.mikepenz.aboutlibraries.core)
    implementation(libs.mikepenz.aboutlibraries.compose)
    implementation(libs.patrickgold.jetpref.datastore.model)
    ksp(libs.patrickgold.jetpref.datastore.model.processor)
    implementation(libs.patrickgold.jetpref.datastore.ui)
    implementation(libs.patrickgold.jetpref.material.ui)

    implementation(projects.lib.android)
    implementation(projects.lib.color)
    implementation(projects.lib.compose)
    implementation(projects.lib.kotlin)
    implementation(projects.lib.snygg)

    testImplementation(libs.kotlin.test.junit5)
}

fun getGitCommitHash(short: Boolean = false): Provider<String> {
    if (!File(".git").exists()) {
        return providers.provider { "null" }
    }

    val execProvider = providers.exec {
        if (short) {
            commandLine("git", "rev-parse", "--short", "HEAD")
        } else {
            commandLine("git", "rev-parse", "HEAD")
        }
    }
    return execProvider.standardOutput.asText.map { it.trim() }
}
