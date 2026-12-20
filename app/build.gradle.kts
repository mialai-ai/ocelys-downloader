// Attention : Code généré par IA
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

// Signature : clé stable restaurée depuis le cache CI (même mécanisme
// qu'Ocelys), passée par l'environnement du workflow. Jamais de clé dans
// le dépôt. Sans ces variables (build local), la variante release est
// produite non signée et n'est pas publiée.
val releaseKeystorePath = System.getenv("OCELYS_DOWNLOADER_KEYSTORE_PATH")
val releaseKeystorePassword = System.getenv("OCELYS_DOWNLOADER_KEYSTORE_PASSWORD")
val releaseKeyAlias = System.getenv("OCELYS_DOWNLOADER_KEY_ALIAS")
val releaseKeyPassword = System.getenv("OCELYS_DOWNLOADER_KEY_PASSWORD")
val hasReleaseSigning = !releaseKeystorePath.isNullOrBlank() &&
    !releaseKeystorePassword.isNullOrBlank() &&
    !releaseKeyAlias.isNullOrBlank() &&
    !releaseKeyPassword.isNullOrBlank()

// Empreinte SHA-256 publique du certificat d'Ocelys (dépôt principal
// historique mialai-ai/ocelys, anciennement orbit-touch), épinglée pour le
// bridge. Surchargeable à la compilation par -PocelysCertSha256=<hex sans
// deux-points>, par exemple pour un build de test d'Ocelys signé autrement.
val ocelysCertSha256 = (project.findProperty("ocelysCertSha256") as String?)
    ?.replace(":", "")?.lowercase()
    ?: "409f16e75a168ca16b4d86295fe51080f76d788d44e4596d4506b20365055089"

android {
    namespace = "dev.miai.ocelys.downloader"
    compileSdk = 35

    defaultConfig {
        applicationId = "dev.miai.ocelys.downloader"
        minSdk = 29
        targetSdk = 35
        versionCode = 3
        versionName = "0.2.1"
        buildConfigField("String", "OCELYS_PACKAGE", "\"dev.miai.orbittouch\"")
        buildConfigField("String", "OCELYS_CERT_SHA256", "\"$ocelysCertSha256\"")
    }

    signingConfigs {
        // Debug explicitement sur la même clé stable que la release, comme
        // Ocelys : sans cela, Gradle peut ignorer le keystore restauré et
        // générer une clé éphémère pour le debug.
        if (hasReleaseSigning) {
            getByName("debug") {
                storeFile = file(releaseKeystorePath!!)
                storePassword = releaseKeystorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
            }
        }
        if (hasReleaseSigning) {
            create("release") {
                storeFile = file(releaseKeystorePath!!)
                storePassword = releaseKeystorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            if (hasReleaseSigning) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
        debug {
            // Même package et même clé stable (cache CI, comme Ocelys) que
            // la release : les pré-releases Obtainium contiennent l'APK
            // release signé par cette clé, installation par-dessus.
            versionNameSuffix = "-debug"
        }
    }

    buildFeatures {
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}
