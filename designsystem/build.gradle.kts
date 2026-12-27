plugins {
    alias(libs.plugins.android.library)
    id("maven-publish")
}

android {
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
                groupId = "dev.designsystem"
                artifactId = "designsystem"
                version = providers.gradleProperty("releaseVersion").orElse("1.0.0").get()
            }
        }
        repositories {
            maven {
                name = "GitHubPackages"
                url = uri(providers.gradleProperty("githubPackagesUrl")
                    .orElse("https://maven.pkg.github.com/OWNER/REPOSITORY").get())
                credentials {
                    username = System.getenv("GITHUB_ACTOR")
                    password = System.getenv("GITHUB_TOKEN")
                }
            }
        }
    }
}