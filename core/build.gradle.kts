plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "virtus.synergy.core"
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
}

dependencies {
    implementation(libs.coreKtx)
    implementation(libs.coroutinesAndroid)
    implementation(libs.lifecycleRuntimeKtx)
    api(libs.lifecycleViewModelKtx)

    implementation(platform(libs.firebaseBom))
    implementation(libs.firebaseCrashlytics)

    testImplementation(libs.junit)
    testImplementation(libs.coroutinesTest)
}