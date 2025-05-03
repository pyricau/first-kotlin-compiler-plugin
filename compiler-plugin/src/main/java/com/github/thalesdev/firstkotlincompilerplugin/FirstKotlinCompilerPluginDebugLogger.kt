package com.github.thalesdev.firstkotlincompilerplugin

import com.github.thalesdev.firstkotlincompilerplugin.LogLevel.ERROR
import com.github.thalesdev.firstkotlincompilerplugin.LogLevel.INFO
import com.github.thalesdev.firstkotlincompilerplugin.LogLevel.WARNING
import org.jetbrains.kotlin.cli.common.messages.CompilerMessageSeverity
import org.jetbrains.kotlin.cli.common.messages.MessageCollector


enum class LogLevel(val severity: CompilerMessageSeverity) {
    INFO (CompilerMessageSeverity.INFO),
    WARNING (CompilerMessageSeverity.WARNING),
    ERROR (CompilerMessageSeverity.ERROR),
}


data class FirstKotlinCompilerDebugLogger (
    val debug: Boolean,
    val messageCollector: MessageCollector
) {

    fun log(
        level: LogLevel,
        message: String,
        vararg args: Any?
    ) {
        if (debug) {
            messageCollector.report(
                level.severity,
                String.format(message, *args)
            )
        }
    }


    fun info(
        message: String,
        vararg args: Any?
    ) {
        log(INFO, message, *args)
    }

    fun warning(
        message: String,
        vararg args: Any?
    ) {
        log(WARNING, message, *args)
    }

    fun error(
        message: String,
        cause: Throwable? = null,
        vararg args: Any?
    ) {
        log(ERROR, message, *args)
        cause?.let {
            messageCollector.report(
                ERROR.severity,
                it.message ?: "Unknown error"
            )
        }
    }

}
