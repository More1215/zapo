// Module data : API Xtream (Retrofit/OkHttp), cache Room, préférences DataStore,
// chiffrement des identifiants, et implémentations des repositories du domain.
plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
    alias(libs.plugins.room)
}

android {
    namespace = "dev.mytv.data"
    // Les dernières bibliothèques AndroidX exigent de compiler contre l'API 37.1+.
    compileSdk {
        version = release(37) { minorApiLevel = 2 }
    }

    defaultConfig {
        minSdk = 25
        consumerProguardFiles("consumer-rules.pro")
    }


    buildFeatures {
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    // Tests JVM : les appels à android.util.Log (logs de debug) ne font rien au lieu de planter.
    testOptions {
        unitTests.isReturnDefaultValues = true
    }
}

// Schémas Room versionnés dans git : indispensables pour écrire les migrations plus tard.
room {
    schemaDirectory("$projectDir/schemas")
}

dependencies {
    api(project(":domain"))
    api(project(":core"))

    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.serialization.json)

    implementation(libs.retrofit)
    implementation(libs.retrofit.kotlinx.serialization)
    api(libs.okhttp) // exposé : l'app réutilisera le même client pour Coil et Media3
    implementation(libs.okhttp.logging)
    implementation(libs.okhttp.doh)

    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    implementation(libs.room.paging)
    ksp(libs.room.compiler)

    implementation(libs.androidx.datastore.preferences)

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.okhttp.mockwebserver)
    testImplementation(libs.kxml2)
}
