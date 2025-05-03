package com.github.thalesdev.firstkotlincompilerplugin

import org.gradle.api.Project
import org.gradle.api.provider.Provider
import org.jetbrains.kotlin.gradle.plugin.KotlinCompilation
import org.jetbrains.kotlin.gradle.plugin.KotlinCompilerPluginSupportPlugin
import org.jetbrains.kotlin.gradle.plugin.SubpluginArtifact
import org.jetbrains.kotlin.gradle.plugin.SubpluginOption

open class FirstKotlinCompilerPluginExtension {
  var enabled: Boolean = true
}

class FirstKotlinCompilerPluginGradlePlugin : KotlinCompilerPluginSupportPlugin {

  private var extension = FirstKotlinCompilerPluginExtension()

  override fun applyToCompilation(
      kotlinCompilation: KotlinCompilation<*>
  ): Provider<List<SubpluginOption>> {
    extension =
        kotlinCompilation.target.project.extensions.findByType(
            FirstKotlinCompilerPluginExtension::class.java) ?: FirstKotlinCompilerPluginExtension()

    return kotlinCompilation.project.provider {
      mutableListOf(SubpluginOption("enabled", extension.enabled.toString()))
    }
  }

  override fun getCompilerPluginId(): String = "com.github.thalesdev.first-kotlin-compiler-plugin"

  override fun getPluginArtifact(): SubpluginArtifact =
      SubpluginArtifact(
          groupId = "com.github.thalesdev",
          artifactId = "first-kotlin-compiler-plugin",
          version = "1.0.0",
      )

  override fun isApplicable(kotlinCompilation: KotlinCompilation<*>): Boolean = true

  override fun apply(target: Project) {
    target.extensions.create(
        "firstKotlinCompilerPlugin", FirstKotlinCompilerPluginExtension::class.java)
    super.apply(target)
  }
}
