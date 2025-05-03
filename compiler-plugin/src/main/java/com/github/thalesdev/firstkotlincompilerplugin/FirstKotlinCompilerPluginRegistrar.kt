package com.github.thalesdev.firstkotlincompilerplugin

import com.github.thalesdev.firstkotlincompilerplugin.FirstKotlinCompilerPluginCommandLineProcessor.Companion.KEY_ENABLED
import com.github.thalesdev.firstkotlincompilerplugin.transformer.FirstKotlinCompilerPluginIrGenerationExtension
import com.google.auto.service.AutoService
import org.jetbrains.kotlin.backend.common.extensions.IrGenerationExtension
import org.jetbrains.kotlin.cli.common.messages.MessageCollector.Companion.NONE
import org.jetbrains.kotlin.compiler.plugin.CompilerPluginRegistrar
import org.jetbrains.kotlin.compiler.plugin.ExperimentalCompilerApi
import org.jetbrains.kotlin.config.CommonConfigurationKeys.MESSAGE_COLLECTOR_KEY
import org.jetbrains.kotlin.config.CompilerConfiguration

@OptIn(ExperimentalCompilerApi::class)
@AutoService(CompilerPluginRegistrar::class)
class FirstKotlinCompilerPluginRegistrar : CompilerPluginRegistrar() {
    override val supportsK2: Boolean = true

    override fun ExtensionStorage.registerExtensions(configuration: CompilerConfiguration) {

        if (configuration[KEY_ENABLED] == false) return

        val messageCollector = configuration.get(MESSAGE_COLLECTOR_KEY, NONE)

        IrGenerationExtension.registerExtension(
            FirstKotlinCompilerPluginIrGenerationExtension(
                FirstKotlinCompilerDebugLogger(true, messageCollector)
            )
        )
    }
}
