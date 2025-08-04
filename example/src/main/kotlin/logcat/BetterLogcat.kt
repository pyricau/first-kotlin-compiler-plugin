package logcat

inline fun betterLogcat(
    tag: String = __FILE__,
    priority: LogPriority = LogPriority.DEBUG,
    message: () -> String
) {
    logcat(tag, priority, message)
}

@get:JvmSynthetic
@get:JvmName("__FILE__")
val __FILE__: String get() = TODO("Tag was not replaced by compiler. Did you apply the compiler plugin?")