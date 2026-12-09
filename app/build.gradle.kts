plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("com.google.devtools.ksp")
    // Kover: reporte de cobertura de pruebas (gradlew koverHtmlReport)
    id("org.jetbrains.kotlinx.kover") version "0.8.3"
}

android {
    namespace = "cl.aldemar.trazamar"
    compileSdk = 34

    defaultConfig {
        applicationId = "cl.aldemar.trazamar"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    buildFeatures {
        compose = true
    }

    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.14"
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

dependencies {
    // Core / Compose
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.4")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.4")
    implementation("androidx.activity:activity-compose:1.9.1")
    implementation(platform("androidx.compose:compose-bom:2024.06.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.compose.material3:material3")

    // Navegación
    implementation("androidx.navigation:navigation-compose:2.7.7")

    // Room (persistencia local / offline)
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")

    // Retrofit + Gson: consumir el backend Spring Boot (API REST) y la API externa
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")

    // DataStore (sesión: token + rol)
    implementation("androidx.datastore:datastore-preferences:1.1.1")

    // Carga de imágenes
    implementation("io.coil-kt:coil-compose:2.6.0")

    // Corrutinas
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")

    testImplementation("junit:junit:4.13.2")
    // MockK: crear "dobles" de prueba (simular la API sin internet)
    testImplementation("io.mockk:mockk:1.13.12")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.8.1")
    androidTestImplementation("androidx.test.ext:junit:1.3.0")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.7.0")
    // Versiones nuevas de androidx.test: necesarias para emuladores con Android 15 o superior
    androidTestImplementation("androidx.test:runner:1.7.0")
    androidTestImplementation("androidx.test:core:1.7.0")
    androidTestImplementation("androidx.test:rules:1.7.0")
    androidTestImplementation(platform("androidx.compose:compose-bom:2024.06.00"))
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}

// Fuerza Espresso 3.7.0 (las anteriores fallan en Android 16+ con "InputManager.getInstance")
configurations.all {
    resolutionStrategy {
        force("androidx.test.espresso:espresso-core:3.7.0")
        force("androidx.test:runner:1.7.0")
        force("androidx.test:core:1.7.0")
        force("androidx.test:monitor:1.8.0")
    }
}

// Kover: la cobertura unitaria se mide sobre la CAPA DE LÓGICA
// (reglas de negocio, validaciones, utilidades de auth y la integración con la API externa).
// Las pantallas (Compose), Room y la navegación se validan con las pruebas funcionales de androidTest.
// Reporte: ./gradlew koverHtmlReportDebug  ->  app/build/reports/kover/htmlDebug/index.html
kover {
    reports {
        filters {
            includes {
                classes(
                    "cl.aldemar.trazamar.util.*",
                    "cl.aldemar.trazamar.data.repository.ClimaMarino*",
                    "cl.aldemar.trazamar.data.repository.ResultadoApi*",
                    "cl.aldemar.trazamar.data.repository.AuthRepositoryKt",
                    "cl.aldemar.trazamar.ui.screens.home.ClimaMarino*",
                )
            }
        }
    }
}
