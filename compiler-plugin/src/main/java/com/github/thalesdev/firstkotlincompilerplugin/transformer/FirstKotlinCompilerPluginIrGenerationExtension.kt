package com.github.thalesdev.firstkotlincompilerplugin.transformer

import com.github.thalesdev.firstkotlincompilerplugin.FirstKotlinCompilerDebugLogger
import org.jetbrains.kotlin.backend.common.extensions.IrGenerationExtension
import org.jetbrains.kotlin.backend.common.extensions.IrPluginContext
import org.jetbrains.kotlin.ir.declarations.IrModuleFragment

internal class FirstKotlinCompilerPluginIrGenerationExtension(
    private val firstKotlinCompilerDebugLogger: FirstKotlinCompilerDebugLogger,
): IrGenerationExtension {
    override fun generate(
        moduleFragment: IrModuleFragment,
        pluginContext: IrPluginContext
    ) {
        moduleFragment.transform(
            FirstKotlinCompilerPluginElementTransformer(
                pluginContext,
                firstKotlinCompilerDebugLogger,
            ),
            null
        )
    }

}
