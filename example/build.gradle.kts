import com.github.thalesdev.firstkotlincompilerplugin.FirstKotlinCompilerPluginExtension

dependencies {
    compileOnly(project(":compiler-plugin"))
    kotlinCompilerPluginClasspath(project(":compiler-plugin"))
}

apply(plugin = "first-kotlin-compiler-plugin")

configure<FirstKotlinCompilerPluginExtension> { enabled = true }