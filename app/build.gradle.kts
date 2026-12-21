plugins {
    id("com.android.application")
}

android {
    namespace = "com.bloqueador.ligacoes"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.bloqueador.ligacoes"
        // Android 10+: necessário para o papel de "app de triagem de chamadas" (RoleManager).
        minSdk = 29
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            // Assinado com a chave de debug só para instalar no seu próprio celular.
            // Para publicar na Play Store, troque por uma chave de release.
            signingConfig = signingConfigs.getByName("debug")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

// Sem bibliotecas extras (nem AppCompat): APK pequeno e pouca memória.
dependencies {}
