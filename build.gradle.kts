plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.kapt)
}

buildscript {
    repositories {
        mavenCentral()
        mavenLocal()
        gradlePluginPortal()
        google()
    }

    dependencies { classpath("com.github.thalesdev:first-kotlin-compiler-plugin:${libs.versions.project.get()}") }
}

apply { plugin("first-kotlin-compiler-plugin") }


allprojects {
    apply {
        plugin("org.jetbrains.kotlin.jvm")
        plugin("org.jetbrains.kotlin.kapt")
    }

    group = "com.github.thalesdev"
    version = rootProject.libs.versions.project.get()

    repositories {
        mavenCentral()
        mavenLocal()
        gradlePluginPortal()
        google()
    }

    dependencies { testImplementation(rootProject.libs.kotlin.test) }

    tasks {
        test {
            useJUnitPlatform()
            testLogging {
                events("passed", "skipped", "failed")
                showStandardStreams = true
            }
        }
    }
    kotlin { jvmToolchain(21) }
}
