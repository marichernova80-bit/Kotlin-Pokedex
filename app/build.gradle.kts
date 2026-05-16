plugins {
    id("com.android.application")
    id("kotlin-android")
    id("kotlin-parcelize")
    id("kotlin-kapt")
    id("androidx.navigation.safeargs.kotlin")
    id("io.qameta.allure") version "2.11.2"
}

apply(from = "../ktlint.gradle.kts")

android {
    compileSdk = 33
    buildToolsVersion = "33.0.0"

    defaultConfig {
        applicationId = "dev.marcosfarias.pokedex"
        minSdk = 23
        targetSdk = 33
        versionCode = 1
        versionName = "1.0"

      //  testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        testInstrumentationRunner = "com.kaspersky.kaspresso.runner.KaspressoRunner"
    }

    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }

    kotlinOptions {
        jvmTarget = JavaVersion.VERSION_1_8.toString()
    }

    buildFeatures {
        viewBinding = true
    }

    namespace = "dev.marcosfarias.pokedex"
}

dependencies {
    implementation(fileTree(mapOf("dir" to "libs", "include" to listOf("*.jar"))))

    // Architecture
    implementation("androidx.appcompat:appcompat:1.6.1")

    implementation("androidx.navigation:navigation-ui-ktx:2.5.3")
    implementation("androidx.navigation:navigation-fragment-ktx:2.5.3")

    implementation("androidx.lifecycle:lifecycle-extensions:2.2.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation("androidx.coordinatorlayout:coordinatorlayout:1.2.0")

    // Material
    implementation("com.google.android.material:material:1.8.0")

    // Third Party
    implementation("com.leinardi.android:speed-dial:3.3.0")

    // Retrofit
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")

    // Persistence
    implementation("androidx.room:room-runtime:2.5.0")
    kapt("androidx.room:room-compiler:2.5.0")

    // Glide
    kapt("com.github.bumptech.glide:compiler:4.13.2")
    implementation("com.github.bumptech.glide:glide:4.13.2")

    // Koin
    implementation("io.insert-koin:koin-android:3.2.0")
    implementation("io.insert-koin:koin-core:3.2.0")

    // Unit tests
    testImplementation("junit:junit:4.13.2")
    testImplementation("androidx.arch.core:core-testing:2.2.0")
    testImplementation("io.mockk:mockk:1.12.4")
    testImplementation("io.mockk:mockk-agent-jvm:1.12.4")

    // Android tests
    androidTestImplementation("androidx.test:core:1.5.0")

    androidTestImplementation("androidx.test.ext:junit:1.1.5")

    androidTestImplementation("androidx.test:runner:1.5.2")
    androidTestImplementation("androidx.test:rules:1.5.0")

    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
    androidTestImplementation("androidx.test.espresso:espresso-contrib:3.5.1")
    androidTestImplementation("androidx.test.espresso:espresso-intents:3.5.1")

    androidTestImplementation("androidx.navigation:navigation-testing:2.5.3")

    debugImplementation("androidx.fragment:fragment-testing:1.5.5")

    androidTestImplementation("io.mockk:mockk-android:1.12.4")

    androidTestImplementation("androidx.test.services:storage:1.5.0")
    androidTestUtil("androidx.test.services:test-services:1.5.0")

// UiAutomator
    androidTestImplementation("androidx.test.uiautomator:uiautomator:2.2.0")

// Allure
    androidTestImplementation("io.qameta.allure:allure-kotlin-model:2.4.0")
    androidTestImplementation("io.qameta.allure:allure-kotlin-commons:2.4.0")
    androidTestImplementation("io.qameta.allure:allure-kotlin-junit4:2.4.0")

    androidTestImplementation("com.kaspersky.android-components:kaspresso:1.5.4")
    androidTestImplementation("com.kaspersky.android-components:kaspresso-allure-support:1.5.4")
}

allure {
    version.set("2.24.0")
}

configurations.all {
    resolutionStrategy {
        force("androidx.test:core:1.5.0")
        force("androidx.test.ext:junit:1.1.5")
        force("androidx.test:runner:1.5.2")
        force("androidx.test:rules:1.5.0")

        force("androidx.test.espresso:espresso-core:3.5.1")
        force("androidx.test.espresso:espresso-contrib:3.5.1")
        force("androidx.test.espresso:espresso-intents:3.5.1")

        force("androidx.test.services:storage:1.5.0")
        force("androidx.test.services:test-services:1.5.0")
    }
}

tasks.register<Exec>("clearAllureResults") {
    group = "verification"

    commandLine(
        "sh",
        "-c",
        """
        adb shell rm -rf /storage/emulated/0/Documents/allure-results
        adb shell rm -rf /storage/emulated/0/allure-results
        adb shell rm -rf /storage/emulated/0/allure-tmp
        rm -rf ${rootProject.layout.buildDirectory.dir("allure-results").get().asFile.absolutePath}
        rm -rf ${rootProject.layout.buildDirectory.dir("reports/allure-report").get().asFile.absolutePath}
        """.trimIndent()
    )
}

tasks.register<Exec>("pullAllureResults") {
    group = "verification"
    dependsOn("connectedDebugAndroidTest")

    doFirst {
        val resultsDir = rootProject.layout.buildDirectory.dir("allure-results").get().asFile
        if (resultsDir.exists()) {
            resultsDir.deleteRecursively()
        }
        resultsDir.mkdirs()
    }

    commandLine(
        "sh",
        "-c",
        """
        if adb shell '[ -d /storage/emulated/0/Documents/allure-results ]'; then
            adb pull /storage/emulated/0/Documents/allure-results/. ${rootProject.layout.buildDirectory.dir("allure-results").get().asFile.absolutePath}
        elif adb shell '[ -d /storage/emulated/0/allure-results ]'; then
            adb pull /storage/emulated/0/allure-results/. ${rootProject.layout.buildDirectory.dir("allure-results").get().asFile.absolutePath}
        else
            echo "No Allure results found on device"
            exit 1
        fi
        """.trimIndent()
    )
}

tasks.register<Exec>("generateAllureReport") {
    group = "verification"
    dependsOn("pullAllureResults")

    commandLine(
        "allure",
        "generate",
        rootProject.layout.buildDirectory.dir("allure-results").get().asFile.absolutePath,
        "--clean",
        "-o",
        rootProject.layout.buildDirectory.dir("reports/allure-report").get().asFile.absolutePath
    )
}