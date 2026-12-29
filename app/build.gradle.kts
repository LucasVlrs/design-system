plugins { alias(libs.plugins.android.application) }

android {
    buildFeatures { dataBinding = true }
    namespace = "com.example.designsystem"
    compileSdk { version = release(37) }
    defaultConfig {
        applicationId = "com.example.designsystem"
        minSdk = 23
        targetSdk = 37
    }
}

dependencies {
    implementation(project(":designsystem"))
    implementation(libs.appcompat)
    implementation(libs.core)
    implementation(libs.constraintlayout)
}
