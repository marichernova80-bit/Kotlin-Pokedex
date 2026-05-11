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
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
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
    kapt("org.xerial:sqlite-jdbc:3.36.0.3")

    // Glide
    implementation("com.github.bumptech.glide:glide:4.13.2")
    kapt("com.github.bumptech.glide:compiler:4.13.2")

    // Koin
    implementation("io.insert-koin:koin-android:3.2.0")
    implementation("io.insert-koin:koin-core:3.2.0")

    // Unit tests
    testImplementation("junit:junit:4.13.2")
    testImplementation("io.mockk:mockk:1.13.8")
    testImplementation("io.mockk:mockk-agent-jvm:1.12.4")
    testImplementation("androidx.arch.core:core-testing:2.2.0")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.7.3")
    testImplementation("io.qameta.allure:allure-junit4:2.24.0")

// Instrumented tests
    androidTestImplementation("androidx.test:core:1.5.0")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test:runner:1.5.2")
    androidTestImplementation("androidx.test:rules:1.5.0")

    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
    androidTestImplementation("androidx.test.espresso:espresso-contrib:3.5.1")
    androidTestImplementation("androidx.navigation:navigation-testing:2.5.3")

    androidTestImplementation("io.mockk:mockk-android:1.12.4")

    androidTestImplementation("com.kaspersky.android-components:kaspresso:1.5.4")
    androidTestImplementation("com.kaspersky.android-components:kaspresso-allure-support:1.5.4")



     debugImplementation("androidx.fragment:fragment-testing:1.5.5")
    androidTestImplementation("androidx.navigation:navigation-testing:2.5.3")
}

allure {
    version.set("2.24.0")
}

tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
    kotlinOptions {
        jvmTarget = "11"
    }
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
    }
}

tasks.register<Exec>("pullAllureResults") {
    group = "verification"
    dependsOn("connectedDebugAndroidTest")

    doFirst {
        val resultsDir = rootProject.layout.buildDirectory.dir("allure-results").get().asFile
        if (resultsDir.exists()) resultsDir.deleteRecursively()
        resultsDir.mkdirs()
    }

    commandLine(
        "sh",
        "-c",
        """
        if adb shell '[ -d /storage/emulated/0/Documents/allure-results ]'; then
          adb pull /storage/emulated/0/Documents/allure-results/. ${rootProject.layout.buildDirectory.dir("allure-results").get().asFile.absolutePath}
        else
          echo "No Allure results found on device"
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