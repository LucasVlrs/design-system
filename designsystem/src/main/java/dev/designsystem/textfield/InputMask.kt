package dev.designsystem.textfield

/** 0 accepts a digit, X accepts a letter, and backslash escapes a literal. */
class InputMask(pattern: String) {
    private enum class Kind { DIGIT, LETTER, LITERAL }
    private data class Token(val kind: Kind, val literal: Char = ' ')

    data class Result(val text: String, val raw: String, val positions: List<Int>)

    private val tokens = buildList {
        var escaped = false
        for (character in pattern) {
            when {
                escaped -> {
                    add(Token(Kind.LITERAL, character))
                    escaped = false
                }
                character == '\\' -> escaped = true
                character == '0' -> add(Token(Kind.DIGIT))
                character == 'X' -> add(Token(Kind.LETTER))
                else -> add(Token(Kind.LITERAL, character))
            }
        }
        if (escaped) add(Token(Kind.LITERAL, '\\'))
    }.also { require(it.any { token -> token.kind != Kind.LITERAL }) { "A máscara precisa de 0 ou X." } }

    fun format(input: String): Result {
        val output = StringBuilder()
        val raw = StringBuilder()
        val pending = StringBuilder()
        val positions = mutableListOf<Int>()
        var index = 0

        for (token in tokens) {
            if (token.kind == Kind.LITERAL) {
                if (index < input.length && input[index] == token.literal) index++
                if (token.literal == ')' && raw.isNotEmpty()) {
                    output.append(pending).append(')')
                    pending.setLength(0)
                } else {
                    pending.append(token.literal)
                }
                continue
            }

            var accepted: Char? = null
            while (index < input.length) {
                val character = input[index++]
                val valid = when (token.kind) {
                    Kind.DIGIT -> character.isDigit()
                    Kind.LETTER -> character.isLetter()
                    Kind.LITERAL -> false
                }
                if (valid) {
                    accepted = character
                    break
                }
            }
            if (accepted == null) return Result(output.toString(), raw.toString(), positions)
            output.append(pending)
            pending.setLength(0)
            positions.add(output.length)
            output.append(accepted)
            raw.append(accepted)
        }
        output.append(pending)
        return Result(output.toString(), raw.toString(), positions)
    }
}