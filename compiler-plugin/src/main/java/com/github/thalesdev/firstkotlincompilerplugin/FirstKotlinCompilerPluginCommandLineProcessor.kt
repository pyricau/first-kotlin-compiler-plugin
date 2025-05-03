package com.github.thalesdev.firstkotlincompilerplugin

import com.google.auto.service.AutoService
import org.jetbrains.kotlin.compiler.plugin.AbstractCliOption
import org.jetbrains.kotlin.compiler.plugin.CliOption
import org.jetbrains.kotlin.compiler.plugin.CommandLineProcessor
import org.jetbrains.kotlin.compiler.plugin.ExperimentalCompilerApi
import org.jetbrains.kotlin.config.CompilerConfiguration
import org.jetbrains.kotlin.config.CompilerConfigurationKey

@OptIn(ExperimentalCompilerApi::class)
@AutoService(CommandLineProcessor::class)
class FirstKotlinCompilerPluginCommandLineProcessor: CommandLineProcessor {
    override val pluginId: String = "com.github.thalesdev.first-kotlin-compiler-plugin"
    override val pluginOptions = listOf(
        CliOption(
            optionName = "enabled",
            valueDescription = "<true|false>",
            description = "Enable or disable the plugin",
            required = false,
            allowMultipleOccurrences = false,
        )
    )

    override fun processOption(option: AbstractCliOption, value: String, configuration: CompilerConfiguration) {
        when (option.optionName) {
            "enabled" -> configuration.put(KEY_ENABLED, value.toBoolean())
            else -> throw IllegalArgumentException("Unknown option: ${option.optionName}")
        }
    }


    companion object {
        val KEY_ENABLED = CompilerConfigurationKey<Boolean>("enabled")
    }
}
