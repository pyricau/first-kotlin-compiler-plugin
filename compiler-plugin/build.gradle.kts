plugins { alias(libs.plugins.kotlin.kapt) }

group = "com.github.thalesdev"

version = libs.versions.project.get()

repositories {
  mavenLocal()
  mavenCentral()
  google()
}

dependencies {
  implementation(libs.kotlin.compiler.embeddable)
  compileOnly(libs.auto.service)
  kapt(libs.auto.service)
}
