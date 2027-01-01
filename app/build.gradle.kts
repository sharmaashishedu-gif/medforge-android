plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

val debugKeystore = layout.projectDirectory.file("debug.keystore")
val generateDebugKeystore = tasks.register<Exec>("generateDebugKeystore") {
    onlyIf { !debugKeystore.asFile.exists() }
    outputs.file(debugKeystore)
    commandLine(
        "keytool",
        "-genkeypair",
        "-noprompt",
        "-keystore", debugKeystore.asFile.absolutePath,
        "-storepass", "android",
        "-alias", "androiddebugkey",
        "-keypass", "android",
        "-dname", "CN=Android Debug,O=Android,C=US",
        "-keyalg", "RSA",
        "-keysize", "2048",
        "-validity", "10000"
    )
}

android {
    namespace = "com.medforge.app"
    compileSdk = 34

    signingConfigs {
        create("localDebug") {
            storeFile = debugKeystore.asFile
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
    }

    defaultConfig {
        applicationId = "com.medforge.app"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildTypes {
        getByName("debug") {
            signingConfig = signingConfigs.getByName("localDebug")
        }
    }
}

tasks.named("preBuild") {
    dependsOn(generateDebugKeystore)
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("androidx.webkit:webkit:1.11.0")
}
