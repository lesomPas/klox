package com.interpreters.lox

import com.interpreters.lox.Token
import com.interpreters.lox.TokenType

class Lexer(
    private val source: String,
    private val tokens: MutableList<Token> = mutableListOf<Token>(),
    private var start: Int = 0,
    private var current: Int = 0,
    private var line: Int = 1
) {
    private val keywords = mapOf<String, TokenType>(
        "and" to TokenType.AND,
        "class" to TokenType.CLASS,
        "else" to TokenType.ELSE,
        "false" to TokenType.FALSE,
        "for" to TokenType.FOR,
        "fun" to TokenType.FUN,
        "if" to TokenType.IF,
        "nil" to TokenType.NIL,
        "or" to TokenType.OR,
        "print" to TokenType.PRINT,
        "return" to TokenType.RETURN,
        "super" to TokenType.SUPER,
        "this" to TokenType.THIS,
        "true" to TokenType.TRUE,
        "var" to TokenType.VAR,
        "while" to TokenType.WHILE,
    )

    private fun isAtEnd(): Boolean {
        return current >= source.length
    }

    private fun advance(): Char {
        return source[current++]
    }

    private fun match(expected: Char): Boolean {
        if (isAtEnd())
            return false
        if (source[current] != expected)
            return false
        current++
        return true
    }

    private fun peek(): Char? {
        if (isAtEnd())
            return null
        return source[current]
    }

    private fun peekNext(): Char? {
        if (current + 1 >= source.length)
            return null
        return source[current + 1]
    }

    private fun addToken(type: TokenType) {
        addToken(type, null)
    }

    private fun addToken(type: TokenType, literal: Any?) {
        val text = source.substring(start, current)
        tokens.add(Token(type, text, literal, line))
    }

    private fun string() {
        while (peek() != '"' && !isAtEnd()) {
            if (peek() == '\n') line++
            advance()
        }

        if (isAtEnd()) {
            Lox.error(line, "Unterminated string")
            return
        }
        advance()
        val text = source.substring(start + 1, current - 1)
        addToken(TokenType.STRING, text)
    }

    private fun commit() {
        while ((peek() != '*' || peekNext() != '/') && !isAtEnd()) {
            if (peek() == '\n') line++
            advance()
        }
        if (isAtEnd()) {
            Lox.error(line, "Unterminated commit")
            return
        }
        advance()
        advance()
    }

    private fun isDigit(c: Char?): Boolean {
        return c in '0'..'9'
    }

    private fun isAlpha(c: Char?): Boolean {
        return (c in 'a' .. 'z') || (c in 'A' .. 'Z') || (c == '_')
    }

    private fun isAlphaNumeric(c: Char?): Boolean {
        return  isAlpha(c) || isDigit(c)
    }

    private fun number() {
        while (isDigit(peek()))
            advance()

        if (peek() == '.' && isDigit(peekNext())) {
            advance()
            while (isDigit(peek()))
                advance()
        }
        addToken(TokenType.NUMBER, source.substring(start, current).toDouble())
    }

    private fun identifier() {
        while (isAlphaNumeric(peek()))
            advance()

        val text = source.substring(start, current)
        val type = keywords.getOrDefault(text, TokenType.IDENTIFIER)
        addToken(type)
    }

    private fun lexToken() {
        val c = advance()

        when (c) {
            '(' -> addToken(TokenType.LEFT_PAREN)
            ')' -> addToken(TokenType.RIGHT_PAREN)
            '{' -> addToken(TokenType.LEFT_BRACE)
            '}' -> addToken(TokenType.RIGHT_BRACE)
            ',' -> addToken(TokenType.COMMA)
            '.' -> addToken(TokenType.DOT)
            '-' -> addToken(TokenType.MINUS)
            '+' -> addToken(TokenType.PLUS)
            ';' -> addToken(TokenType.SEMICOLON)
            '*' -> addToken(TokenType.STAR)
            '!' -> addToken(if (match('=')) TokenType.BANG_EQUAL else TokenType.BANG)
            '=' -> addToken(if (match('=')) TokenType.EQUAL_EQUAL else TokenType.EQUAL)
            '<' -> addToken(if (match('=')) TokenType.LESS_EQUAL else TokenType.LESS)
            '>' -> addToken(if (match('=')) TokenType.GREATER_EQUAL else TokenType.GREATER)
            '/' -> {
                if (match('/')) {
                    while (peek() != '\n' && !isAtEnd())
                        advance()
                }
                else if (match('*')) {
                    commit()
                }
                else {
                    addToken(TokenType.SLASH)
                }
            }
            ' ', '\r', '\t' -> {}
            '\n' -> line++
            '"' -> string()
            else -> {
                if (isDigit(c)) {
                    number()
                }
                else if (isAlphaNumeric(c)) {
                    identifier()
                }
                else {
                    Lox.hadError = true
                    Lox.error(line, "Unexpected character '$c'")
                }
            }
        }
    }

    fun lex(): List<Token> {
        while (!isAtEnd()) {
            start = current
            lexToken()
        }
        tokens.add(Token(TokenType.EOF, "", null, line))
        return tokens
    }
}