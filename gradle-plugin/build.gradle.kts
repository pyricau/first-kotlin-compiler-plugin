plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.kapt)
    id("java-gradle-plugin")
}

group = "com.github.thalesdev"

version = "1.0.0"

allprojects {
    repositories {
        mavenLocal()
        mavenCentral()
        google()
    }
}

dependencies { implementation("org.jetbrains.kotlin:kotlin-gradle-plugin-api:2.1.20") }

gradlePlugin {
    plugins {
        create("first-kotlin-compiler-plugin") {
            id = "first-kotlin-compiler-plugin"
            implementationClass =
                "com.github.thalesdev.firstkotlincompilerplugin.FirstKotlinCompilerPluginGradlePlugin"
        }
    }
}
