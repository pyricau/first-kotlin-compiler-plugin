import com.github.thalesdev.firstkotlincompilerplugin.FirstKotlinCompilerPluginExtension

dependencies {
    compileOnly(project(":compiler-plugin"))
    kotlinCompilerPluginClasspath(project(":compiler-plugin"))
    implementation("com.squareup.logcat:logcat:0.4")
}

apply(plugin = "first-kotlin-compiler-plugin")

configure<FirstKotlinCompilerPluginExtension> { enabled = true }