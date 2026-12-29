plugins {
    alias(libs.plugins.android.library)
    id("maven-publish")
}

android {
    buildFeatures { dataBinding = true }
    namespace = "dev.designsystem"
    compileSdk { version = release(37) }
    defaultConfig { minSdk = 23 }
    publishing { singleVariant("release") { withSourcesJar() } }
}

dependencies {
    implementation(libs.core)
    implementation(libs.constraintlayout)
    testImplementation(libs.junit)
}

afterEvaluate {
    publishing {
        publications {
            create<MavenPublication>("release") {
                from(components["release"])
                groupId = "com.github.LucasVlrs.design-system"
                artifactId = "designsystem"
                version = providers.environmentVariable("VERSION").orElse("local").get()
            }
        }
    }
}
