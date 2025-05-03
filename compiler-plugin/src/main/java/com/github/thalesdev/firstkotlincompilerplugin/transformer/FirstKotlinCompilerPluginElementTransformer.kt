package com.github.thalesdev.firstkotlincompilerplugin.transformer

import com.github.thalesdev.firstkotlincompilerplugin.FirstKotlinCompilerDebugLogger
import org.jetbrains.kotlin.backend.common.IrElementTransformerVoidWithContext
import org.jetbrains.kotlin.backend.common.extensions.IrPluginContext
import org.jetbrains.kotlin.backend.common.lower.DeclarationIrBuilder
import org.jetbrains.kotlin.ir.IrBuiltIns
import org.jetbrains.kotlin.ir.IrStatement
import org.jetbrains.kotlin.ir.builders.irCall
import org.jetbrains.kotlin.ir.builders.irString
import org.jetbrains.kotlin.ir.declarations.IrSimpleFunction
import org.jetbrains.kotlin.ir.declarations.createBlockBody
import org.jetbrains.kotlin.ir.expressions.IrBlockBody
import org.jetbrains.kotlin.ir.expressions.IrBody
import org.jetbrains.kotlin.ir.symbols.UnsafeDuringIrConstructionAPI
import org.jetbrains.kotlin.ir.types.IrType
import org.jetbrains.kotlin.ir.types.IrTypeSystemContextImpl
import org.jetbrains.kotlin.ir.util.isSubtypeOf
import org.jetbrains.kotlin.name.CallableId
import org.jetbrains.kotlin.name.FqName
import org.jetbrains.kotlin.name.Name

internal class FirstKotlinCompilerPluginElementTransformer(
    private val pluginContext: IrPluginContext,
    private val firstKotlinCompilerDebugLogger: FirstKotlinCompilerDebugLogger
) : IrElementTransformerVoidWithContext() {

    override fun visitSimpleFunction(declaration: IrSimpleFunction): IrStatement {
        declaration.body =
            declaration.body?.let { body ->
                firstKotlinCompilerDebugLogger.info("Transforming function: %s", declaration.name)
                transformFunctionBody(declaration, body)
            }
        return super.visitSimpleFunction(declaration)
    }

    @OptIn(UnsafeDuringIrConstructionAPI::class)
    private fun transformFunctionBody(function: IrSimpleFunction, body: IrBody): IrBody {

        val irFactory = pluginContext.irFactory
        val builder = DeclarationIrBuilder(pluginContext, function.symbol)

        val printlnSymbol =
            PRINTLN_REF.resolveReference(pluginContext).single {
                val parameters = it.owner.valueParameters
                parameters.size == 1 &&
                        parameters[0].type.isSubtypeOfStringType(builtIns = pluginContext.irBuiltIns)
            }

        val printHelloWorld =
            builder.irCall(printlnSymbol).apply {
                putValueArgument(0, builder.irString("Hello World! From plugin"))
            }

        return if (body is IrBlockBody) {
            irFactory.createBlockBody(
                body.startOffset, body.endOffset, listOf<IrStatement>(printHelloWorld) + body.statements
            )
        } else {
            body
        }
    }

    companion object {
        val PRINTLN_REF =
            CallableId(
                FqName("kotlin.io"),
                Name.identifier("println"),
            )
    }
}

inline fun CallableId.resolveReference(
    pluginContext: IrPluginContext,
) = pluginContext.referenceFunctions(this)

fun IrType.isSubtypeOfStringType(builtIns: IrBuiltIns): Boolean {
    return builtIns.stringType.isSubtypeOf(
        this, IrTypeSystemContextImpl(builtIns)
    ) // sim, invertido: String <: Any?
}
