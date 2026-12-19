import java.util.Properties

plugins { id("com.android.application") }

// Chiave di caricamento su Google Play, fuori dal repository: percorso da IRTV_KEYSTORE_PROPS oppure
// ~/.config/ir-remote-tv/keystore.properties (storeFile, storePassword, keyAlias, keyPassword).
// Se il file non c'è, la versione release viene firmata con la chiave di debug.
val releaseProps = Properties().apply {
    val f = file(System.getenv("IRTV_KEYSTORE_PROPS") ?: "${System.getProperty("user.home")}/.config/ir-remote-tv/keystore.properties")
    if (f.isFile) f.inputStream().use { load(it) }
}

android {
    namespace = "app.telecomandoir"
    compileSdk = 36
    defaultConfig {
        applicationId = "app.telecomandoir"
        minSdk = 19          // ConsumerIrManager esiste dalla 4.4
        targetSdk = 36       // richiesto da Google Play per le app nuove
        versionCode = 7
        versionName = "2.3.1"
    }
    signingConfigs {
        if (releaseProps.getProperty("storeFile") != null) create("release") {
            storeFile = file(releaseProps.getProperty("storeFile")); storePassword = releaseProps.getProperty("storePassword")
            keyAlias = releaseProps.getProperty("keyAlias"); keyPassword = releaseProps.getProperty("keyPassword")
        }
    }
    buildTypes { release { isMinifyEnabled = true; isShrinkResources = true; signingConfig = signingConfigs.findByName("release") ?: signingConfigs.getByName("debug") } }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_1_8; targetCompatibility = JavaVersion.VERSION_1_8 }
    testOptions { unitTests.isIncludeAndroidResources = true }
    lint { abortOnError = false; checkReleaseBuilds = false }
}

dependencies {
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20231013")
    testImplementation("org.robolectric:robolectric:4.14.1")
}
