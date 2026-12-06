import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.cleber.palavradodia"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.cleber.suapalavra" // identificador na Play Store (nao pode mudar depois de publicado)
        minSdk = 26
        targetSdk = 37
        versionCode = 3
        versionName = "1.0.2"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // Narracao neural (sherpa-onnx): so celulares ARM e o emulador x86_64
        ndk {
            // -Pabis=arm64-v8a gera um APK menor so para celulares atuais (para mandar a testadores)
            val abis = (project.findProperty("abis") as String?)?.split(",")?.map { it.trim() }
            abiFilters += abis ?: listOf("arm64-v8a", "armeabi-v7a", "x86_64")
        }
    }

    // Assinatura da versao de producao: dados da chave em keystore.properties (fora do Git).
    // Sem esse arquivo, a versao release e assinada com a chave de depuracao (so para testar no celular).
    val arquivoChave = rootProject.file("keystore.properties")
    val chave = Properties().apply { if (arquivoChave.exists()) arquivoChave.inputStream().use { load(it) } }
    signingConfigs {
        if (arquivoChave.exists()) {
            create("loja") {
                storeFile = rootProject.file(chave.getProperty("storeFile"))
                storePassword = chave.getProperty("storePassword")
                keyAlias = chave.getProperty("keyAlias")
                keyPassword = chave.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            signingConfig = if (arquivoChave.exists()) signingConfigs.getByName("loja") else signingConfigs.getByName("debug")
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    androidResources {
        // o modelo de voz e lido direto do APK; sem compressao carrega mais rapido
        noCompress += "onnx"
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)
    // Voz neural offline. Baixada por scripts/preparar-narracao.ps1 (fica na 1.13.8: a 2.0 removeu o espeak-ng)
    implementation(files("libs/sherpa-onnx-static-link-onnxruntime-1.13.8.aar"))
    testImplementation(libs.junit)
    testImplementation(libs.org.json) // org.json real nos testes (no Android ele ja vem no sistema)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}