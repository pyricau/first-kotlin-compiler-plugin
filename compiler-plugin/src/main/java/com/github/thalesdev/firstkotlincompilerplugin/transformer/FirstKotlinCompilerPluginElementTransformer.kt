package com.github.thalesdev.firstkotlincompilerplugin.transformer

import com.github.thalesdev.firstkotlincompilerplugin.FirstKotlinCompilerDebugLogger
import org.jetbrains.kotlin.backend.common.IrElementTransformerVoidWithContext
import org.jetbrains.kotlin.backend.common.extensions.IrPluginContext
import org.jetbrains.kotlin.backend.common.lower.DeclarationIrBuilder
import org.jetbrains.kotlin.ir.backend.js.utils.valueArguments
import org.jetbrains.kotlin.ir.builders.irString
import org.jetbrains.kotlin.ir.declarations.IrFile
import org.jetbrains.kotlin.ir.expressions.IrCall
import org.jetbrains.kotlin.ir.expressions.IrExpression
import org.jetbrains.kotlin.ir.symbols.UnsafeDuringIrConstructionAPI
import org.jetbrains.kotlin.ir.util.kotlinFqName
import org.jetbrains.kotlin.konan.file.File
import org.jetbrains.kotlin.name.FqName

internal class FirstKotlinCompilerPluginElementTransformer(
    private val pluginContext: IrPluginContext,
    private val logger: FirstKotlinCompilerDebugLogger
) : IrElementTransformerVoidWithContext() {

    private val betterLogcat = FqName("logcat.betterLogcat")

    private var visitingFile: IrFile? = null

    override fun visitFileNew(declaration: IrFile): IrFile {
        visitingFile = declaration
        return super.visitFileNew(declaration).also {
            visitingFile = null
        }
    }

    @OptIn(UnsafeDuringIrConstructionAPI::class)
    override fun visitCall(expression: IrCall): IrExpression {
        if (expression.symbol.owner.kotlinFqName == betterLogcat) {
            val visitingFile = visitingFile
            if (visitingFile != null) {
                if (expression.valueArguments[0] == null) {
                    val builder = DeclarationIrBuilder(pluginContext, expression.symbol)
                    val fileName = visitingFile.fileEntry
                        .name
                        // Remove path
                        .substringAfterLast(File.separator)
                        // Remove extension
                        .substringBefore(".")
                    expression.putValueArgument(
                        0,
                        builder.irString(fileName)
                    )
                }
                return expression
            } else {
                logger.warning("Unexpected null visitingFile")
            }
        }
        return super.visitCall(expression)
    }
}
