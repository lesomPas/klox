package com.interpreters.lox

import com.interpreters.lox.Token
import java.io.File
import java.io.IOException
import kotlin.io.readText
import kotlin.system.exitProcess

object Lox {
    var hadError: Boolean = false

    fun runFile(path: String) {
        try {
            val content =  File(path).readText()
            run(content)
            if (hadError) {
                exitProcess(65)
            }
        }
        catch (e: IOException) {
            e.printStackTrace()
            println("Exception occurred")
        }
    }

    fun runPrompt() {
        try {
            while (true) {
                print(">>> ")
                val line = readlnOrNull() ?: break
                run(line)
                hadError = false
            }
        }
        catch (e: IOException) {
            e.printStackTrace()
        }
    }

    private fun run(source: String) {
        val lexer = Lexer(source)
        val tokens: List<Token> = lexer.lex()

        val parser = Parser(tokens)
        val expression: Expr? = parser.parse()

        if (hadError)
            return

        println(AstPrinter().print(expression!!))
        // for (token in tokens) {
        //     println(token)
        // }
    }

    fun error(line: Int, message: String) {
        report(line, "", message)
    }

    fun error(token: Token, message: String) {
        if (token.type == TokenType.EOF) {
            report(token.line, "at end", message)
        }
        else {
            report(token.line, "at ${token.lexeme}", message)
        }
    }

    private fun report(line: Int, where: String, message: String) {
        println(
            "[line $line] $where: $message]"
        )
    }
}

fun main(args : Array<String>) {
    if (args.size > 1) {
        println("Usage: klox [script]")
        exitProcess(64)
    }
    else if (args.size == 1) {
        Lox.runFile(args[0])
    }
    else {
        Lox.runPrompt()
    }
}