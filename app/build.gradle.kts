plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.leonaguillar.userauth"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.leonaguillar.userauth"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // Guarda a estrutura de cada versão do banco, usada para criar e testar migrações
        javaCompileOptions {
            annotationProcessorOptions {
                arguments["room.schemaLocation"] = "$projectDir/schemas"
            }
        }
    }

    buildFeatures {
        viewBinding = true
    }

    testOptions {
        // Nos testes unitários, classes do Android como Log não fazem nada
        unitTests.isReturnDefaultValues = true
    }

    sourceSets {
        // O teste de migração lê a estrutura das versões antigas do banco
        getByName("androidTest").assets.srcDir("$projectDir/schemas")
    }

    buildTypes {
        release {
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
}

dependencies {

    // Interface
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)

    // Estado das telas
    implementation(libs.lifecycle.viewmodel)
    implementation(libs.lifecycle.livedata)

    // Banco de dados
    implementation(libs.room.runtime)
    annotationProcessor(libs.room.compiler)

    // Hash de senha
    implementation(libs.bcrypt)

    // Testes
    testImplementation(libs.junit)
    testImplementation(libs.arch.core.testing)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.room.testing)
}
