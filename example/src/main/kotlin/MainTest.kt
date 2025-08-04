import logcat.LogcatLogger
import logcat.PrintLogger
import logcat.betterLogcat

fun main() {
    LogcatLogger.install()
    LogcatLogger.loggers += PrintLogger

    betterLogcat {
        "My first message with no Tag"
    }

    betterLogcat("Custom Tag") {
        "My second message with custom Tag"
    }
}
