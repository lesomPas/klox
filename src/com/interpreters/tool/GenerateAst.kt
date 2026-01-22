package com.interpreters.tool

import java.io.File

const val outputDir = "C:\\Users\\My TING\\IdeaProjects\\klox\\src\\com\\interpreters\\lox\\"

fun defineAst(outputDir: String, baseName: String, types: List<String>) {
    val path = "$outputDir/$baseName.kt"
    val content = buildString {
        appendLine("package com.interpreters.lox")
        appendLine()
        appendLine("abstract class $baseName {")
        appendLine(defineVisitor(baseName, types))
        for (type in types) {
            val className = type.split("%")[0].trim()
            val fields = type.split("%")[1].trim()
            appendLine(defineType(baseName, className, fields))
        }
        appendLine()
        appendLine("    abstract fun <R> accept(visitor: Visitor<R>): R")
        appendLine("}")
    }
    File(path).writeText(content)
}

fun defineType(baseName: String, className: String, fieldList: String): String {
    return buildString {
        appendLine("    class $className($fieldList) : $baseName() {")
        appendLine("        override fun <R> accept(visitor: Visitor<R>): R = visitor.visit${className}${baseName}(this)")
        appendLine("    }")
    }
}

fun defineVisitor(baseName: String, types: List<String>): String {
    return buildString {
        appendLine("    interface Visitor<R> {")
        for (type in types) {
            val className = type.split("%")[0].trim()
            appendLine("        fun visit${className}${baseName}(${baseName.lowercase()}: $className): R")
        }
        appendLine("    }")
    }
}

fun main() {
    defineAst(outputDir, "Expr", listOf<String>(
        "Binary % val left: Expr, val operator: Token, val right: Expr",
        "Grouping % val expression: Expr",
        "Literal % val value: Any?",
        "Unary % val operator: Token, val right: Expr",
    ))
}