plugins { id("org.gradle.toolchains.foojay-resolver-convention") version "0.8.0" }

rootProject.name = "first-kotlin-compiler-plugin"

includeBuild("gradle-plugin") {
    dependencySubstitution {
        substitute(module("com.github.thalesdev:first-kotlin-compiler-plugin:1.0.0"))
            .using(project(":"))
    }
}

include(":compiler-plugin")

project(":compiler-plugin").projectDir = file("compiler-plugin")

include(":example")
