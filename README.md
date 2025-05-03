# First Kotlin Compiler Plugin

A simple backend Kotlin compiler plugin that demonstrates how to create and use a Kotlin compiler plugin. This plugin adds a "Hello World! From plugin" println statement at the beginning of each function.

> **Note**: This project serves as a learning resource for those interested in Kotlin compiler plugin development. The documentation aims to be comprehensive and beginner-friendly, addressing the lack of accessible resources on this topic.

## Table of Contents
- [Project Overview](#project-overview)
  - [Backend vs Frontend Compiler Plugins](#backend-vs-frontend-compiler-plugins)
- [How to Use the Plugin](#how-to-use-the-plugin)
  - [Add the Plugin to Your Project](#add-the-plugin-to-your-project)
- [How to Create a Kotlin Compiler Plugin (Step-by-Step Guide)](#how-to-create-a-kotlin-compiler-plugin-step-by-step-guide)
  - [1. Project Setup](#1-project-setup)
  - [2. Compiler Plugin Implementation](#2-compiler-plugin-implementation)
  - [3. Gradle Plugin Implementation](#3-gradle-plugin-implementation)
  - [4. Build Configuration](#4-build-configuration)
- [Main Challenges and Solutions](#main-challenges-and-solutions)
  - [1. Limited Documentation](#1-limited-documentation)
  - [2. Complex IR Structure](#2-complex-ir-structure)
  - [3. Compatibility with Different Kotlin Versions](#3-compatibility-with-different-kotlin-versions)
  - [4. Debugging](#4-debugging)
- [Future Plans for This Repository](#future-plans-for-this-repository)
- [Resources and References](#resources-and-references)
  - [Community Examples](#community-examples)
- [Contributing](#contributing)

## Project Overview

This project consists of three main modules:

1. **compiler-plugin**: The actual compiler plugin implementation that transforms Kotlin code during compilation.
2. **gradle-plugin**: A Gradle plugin that makes it easier to apply the compiler plugin in Gradle projects.
3. **example**: A simple example project that demonstrates how to use the plugin.

### Backend vs Frontend Compiler Plugins

This is a **backend compiler plugin** that works with Kotlin's Intermediate Representation (IR). Backend plugins operate after the code has been parsed and analyzed, allowing for powerful code transformations.

Key characteristics of backend plugins:
- They work with IR code rather than source code
- They can modify the structure of the code (add/remove/modify functions, classes, etc.)
- They run after the frontend phase of compilation
- They use `IrGenerationExtension` to register with the compiler

In contrast, frontend plugins work with the Abstract Syntax Tree (AST) and are more focused on analysis rather than transformation.

## How to Use the Plugin

### Add the Plugin to Your Project

1. Add the plugin to your build.gradle.kts file:

```kotlin
plugins {
    kotlin("jvm") version "2.1.20"
    id("first-kotlin-compiler-plugin") version "1.0.0"
}

// Configure the plugin (optional)
configure<com.github.thalesdev.firstkotlincompilerplugin.FirstKotlinCompilerPluginExtension> {
    enabled = true // Default is true
}
```

2. Build your project:

```bash
./gradlew build
```

3. Run your application and observe the "Hello World! From plugin" message at the beginning of each function's execution.

## How to Create a Kotlin Compiler Plugin (Step-by-Step Guide)

### 1. Project Setup

Create a new Gradle project with the following modules:

- **compiler-plugin**: For the actual compiler plugin implementation
- **gradle-plugin**: For the Gradle plugin that applies the compiler plugin
- **example**: For testing the plugin

You can use this project as a template for your own compiler plugin. The structure is designed to be modular and easy to understand.

### 2. Compiler Plugin Implementation

The compiler plugin consists of several key components:

#### a. CommandLineProcessor

This class processes command-line arguments passed to the compiler:

```kotlin
@OptIn(ExperimentalCompilerApi::class)
@AutoService(CommandLineProcessor::class)
class YourPluginCommandLineProcessor: CommandLineProcessor {
    override val pluginId: String = "your.plugin.id"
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
```

#### b. CompilerPluginRegistrar

This class registers the plugin with the Kotlin compiler:

```kotlin
@OptIn(ExperimentalCompilerApi::class)
@AutoService(CompilerPluginRegistrar::class)
class YourPluginRegistrar : CompilerPluginRegistrar() {
    override val supportsK2: Boolean = true

    override fun ExtensionStorage.registerExtensions(configuration: CompilerConfiguration) {
        if (configuration[KEY_ENABLED] == false) return

        val messageCollector = configuration.get(MESSAGE_COLLECTOR_KEY, NONE)

        IrGenerationExtension.registerExtension(
            YourPluginIrGenerationExtension(
                YourPluginDebugLogger(true, messageCollector)
            )
        )
    }
}
```

#### c. IrGenerationExtension

This class is responsible for transforming the IR code:

```kotlin
internal class YourPluginIrGenerationExtension(
    private val logger: YourPluginDebugLogger,
): IrGenerationExtension {
    override fun generate(
        moduleFragment: IrModuleFragment,
        pluginContext: IrPluginContext
    ) {
        moduleFragment.transform(
            YourPluginElementTransformer(
                pluginContext,
                logger,
            ),
            null
        )
    }
}
```

#### d. ElementTransformer

This class performs the actual code transformation:

```kotlin
internal class YourPluginElementTransformer(
    private val pluginContext: IrPluginContext,
    private val logger: YourPluginDebugLogger
) : IrElementTransformerVoidWithContext() {

    override fun visitSimpleFunction(declaration: IrSimpleFunction): IrStatement {
        declaration.body =
            declaration.body?.let { body ->
                logger.info("Transforming function: %s", declaration.name)
                transformFunctionBody(declaration, body)
            }
        return super.visitSimpleFunction(declaration)
    }

    private fun transformFunctionBody(function: IrSimpleFunction, body: IrBody): IrBody {
        // Example transformation logic:
        // This adds a println statement at the beginning of each function

        val irFactory = pluginContext.irFactory
        val builder = DeclarationIrBuilder(pluginContext, function.symbol)

        // Find the println function in the standard library
        val printlnSymbol = findPrintlnFunction(pluginContext)

        // Create a call to println with "Hello World! From plugin" as the argument
        val printHelloWorld = builder.irCall(printlnSymbol).apply {
            putValueArgument(0, builder.irString("Hello World! From plugin"))
        }

        // Add the println call at the beginning of the function body
        return if (body is IrBlockBody) {
            irFactory.createBlockBody(
                body.startOffset, body.endOffset, 
                listOf<IrStatement>(printHelloWorld) + body.statements
            )
        } else {
            body
        }
    }
}
```

### 3. Gradle Plugin Implementation

The Gradle plugin makes it easier to apply the compiler plugin in Gradle projects:

```kotlin
open class YourPluginExtension {
    var enabled: Boolean = true
}

class YourPluginGradlePlugin : KotlinCompilerPluginSupportPlugin {
    private var extension = YourPluginExtension()

    override fun applyToCompilation(
        kotlinCompilation: KotlinCompilation<*>
    ): Provider<List<SubpluginOption>> {
        extension =
            kotlinCompilation.target.project.extensions.findByType(
                YourPluginExtension::class.java) ?: YourPluginExtension()

        return kotlinCompilation.project.provider {
            mutableListOf(SubpluginOption("enabled", extension.enabled.toString()))
        }
    }

    override fun getCompilerPluginId(): String = "your.plugin.id"

    override fun getPluginArtifact(): SubpluginArtifact =
        SubpluginArtifact(
            groupId = "your.group.id",
            artifactId = "your-plugin-artifact-id",
            version = "your.version",
        )

    override fun isApplicable(kotlinCompilation: KotlinCompilation<*>): Boolean = true

    override fun apply(target: Project) {
        target.extensions.create(
            "yourPlugin", YourPluginExtension::class.java)
        super.apply(target)
    }
}
```

### 4. Build Configuration

Set up your build.gradle.kts files for each module:

#### compiler-plugin/build.gradle.kts

```kotlin
plugins {
    kotlin("jvm")
    kotlin("kapt")
}

dependencies {
    implementation("org.jetbrains.kotlin:kotlin-compiler-embeddable:2.1.20")
    compileOnly("com.google.auto.service:auto-service:1.1.1")
    kapt("com.google.auto.service:auto-service:1.1.1")
}
```

#### gradle-plugin/build.gradle.kts

```kotlin
plugins {
    kotlin("jvm")
    kotlin("kapt")
    id("java-gradle-plugin")
}

dependencies {
    implementation("org.jetbrains.kotlin:kotlin-gradle-plugin-api:2.1.20")
}

gradlePlugin {
    plugins {
        create("your-plugin-id") {
            id = "your-plugin-id"
            implementationClass = "your.package.YourPluginGradlePlugin"
        }
    }
}
```

## Main Challenges and Solutions

Creating a Kotlin compiler plugin can be challenging due to several factors:

### 1. Limited Documentation

**Challenge**: The Kotlin compiler API is not well-documented, making it difficult to understand how to implement a compiler plugin.

**Solution**: 
- Study existing compiler plugins in the Kotlin repository
- Look at open-source compiler plugins on GitHub
- Use the Kotlin compiler API source code as documentation
- Experiment with different approaches and observe the results

### 2. Complex IR Structure

**Challenge**: The Intermediate Representation (IR) of Kotlin code is complex and can be difficult to navigate and modify.

**Solution**:
- Use the `IrElementTransformerVoidWithContext` class to traverse the IR tree
- Start with simple transformations and gradually add complexity
- Use logging to understand the IR structure
- Test your plugin with simple code examples first

### 3. Compatibility with Different Kotlin Versions

**Challenge**: The Kotlin compiler API can change between versions, making it difficult to maintain compatibility.

**Solution**:
- Target specific Kotlin versions
- Use the `supportsK2` flag to indicate K2 compiler support
- Test your plugin with different Kotlin versions
- Keep up with Kotlin compiler changes

### 4. Debugging

**Challenge**: Debugging compiler plugins can be difficult because they run during the compilation process.

**Solution**:
- Add extensive logging
- Create a debug logger class
- Use simple test cases
- Gradually add complexity to your transformations

#### Debug Logger Example

Here's an example of a simple debug logger for compiler plugins:

```kotlin
class YourPluginDebugLogger(
    private val isEnabled: Boolean,
    private val messageCollector: MessageCollector
) {
    fun info(message: String, vararg args: Any) {
        if (isEnabled) {
            messageCollector.report(
                CompilerMessageSeverity.INFO,
                "[YourPlugin] " + message.format(*args)
            )
        }
    }

    fun warn(message: String, vararg args: Any) {
        if (isEnabled) {
            messageCollector.report(
                CompilerMessageSeverity.WARNING,
                "[YourPlugin] " + message.format(*args)
            )
        }
    }

    fun error(message: String, vararg args: Any) {
        if (isEnabled) {
            messageCollector.report(
                CompilerMessageSeverity.ERROR,
                "[YourPlugin] " + message.format(*args)
            )
        }
    }
}
```

You can use this logger to track the plugin's execution and debug issues:

```kotlin
// In your transformer
override fun visitSimpleFunction(declaration: IrSimpleFunction): IrStatement {
    logger.info("Visiting function: %s", declaration.name)
    // ...
}
```

## Future Plans for This Repository

This repository aims to become a comprehensive resource for learning how to create Kotlin compiler plugins. Future plans include:

1. Adding more examples of different types of compiler plugins
2. Providing detailed documentation for each example
3. Creating tutorials for common use cases
4. Adding tests to ensure plugin functionality
5. Supporting the latest Kotlin versions
6. Demonstrating integration with popular frameworks

## Resources and References

- [Kotlin Compiler Plugin API](https://kotlinlang.org/docs/reference/compiler-plugins.html)
- [Kotlin IR Backend](https://github.com/JetBrains/kotlin/tree/master/compiler/ir)
- [Kotlin Gradle Plugin API](https://kotlinlang.org/docs/reference/gradle.html)
- [Auto Service](https://github.com/google/auto/tree/master/service)
- [Kotlin Symbol Processing (KSP)](https://kotlinlang.org/docs/ksp-overview.html)

### Community Examples

These open-source projects can serve as additional examples of Kotlin compiler plugins:

- [Arrow Meta](https://github.com/arrow-kt/arrow-meta) - A functional companion to Kotlin's compiler
- [Kotlin Poet](https://github.com/square/kotlinpoet) - A Kotlin API for generating .kt source files
- [Kotlin Compile Testing](https://github.com/tschuchortdev/kotlin-compile-testing) - A library for testing Kotlin compiler code
- [Detekt](https://github.com/detekt/detekt) - A static code analysis tool for Kotlin
- [Kotlin Serialization](https://github.com/Kotlin/kotlinx.serialization) - Kotlin multiplatform serialization

## Contributing

Contributions are welcome! If you have an example of a compiler plugin or improvements to the existing code, please submit a pull request.
