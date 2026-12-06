package com.ampwgen_android.core

import java.security.SecureRandom
import java.util.Locale

enum class SeparatorOption(val mode: String, val label: String) {
    RANDOM("random", "Random (- = @ # $ _ : ,)"),
    DASH("-", "Dash (-)"),
    EQUALS("=", "Equals (=)"),
    AT("@", "At (@)"),
    HASH("#", "Hash (#)"),
    DOLLAR("$", "Dollar ($)"),
    UNDERSCORE("_", "Underscore (_)"),
    COLON(":", "Colon (:)"),
    COMMA(",", "Comma (,)"),
}

/**
 * Pure, zero-Android-dependency passphrase generator matching ampwgen / ampwgen-web v1.0.0 1:1.
 * Uses [SecureRandom.nextInt] (which performs unbiased rejection sampling internally).
 */
class PassphraseGenerator(
    private val words: List<String>,
    private val random: SecureRandom = SecureRandom(),
) {
    init {
        require(words.isNotEmpty()) { "Wordlist must not be empty" }
    }

    fun randomInt(maxExclusive: Int): Int {
        require(maxExclusive > 0) { "maxExclusive must be a positive integer" }
        return random.nextInt(maxExclusive)
    }

    fun pickSeparator(mode: String): String {
        if (mode == RANDOM_MODE) {
            return SEPARATORS[randomInt(SEPARATORS.size)]
        }
        return if (mode in SEPARATORS) mode else "-"
    }

    fun generate(wordCount: Int, sepMode: String = RANDOM_MODE): String {
        val count = wordCount.coerceIn(MIN_WORDS, MAX_WORDS)
        val sep = pickSeparator(sepMode)
        val chosenWords = List(count) {
            capitalizeWord(words[randomInt(words.size)])
        }

        // Random 4-digit number from 1000 to 9999
        val digits = (randomInt(9000) + 1000).toString()

        // 3 random typeable symbols
        val tailSymbols = buildString(TAIL_SYMBOL_COUNT) {
            repeat(TAIL_SYMBOL_COUNT) {
                append(SYMBOLS[randomInt(SYMBOLS.length)])
            }
        }

        return "${chosenWords.joinToString(sep)}$digits$tailSymbols"
    }

    companion object {
        const val MIN_WORDS = 1
        const val MAX_WORDS = 6
        const val DEFAULT_WORDS = 3
        const val RANDOM_MODE = "random"
        const val TAIL_SYMBOL_COUNT = 3

        val SEPARATORS: List<String> = listOf("-", "=", "@", "#", "$", "_", ":", ",")
        const val SYMBOLS: String = "!#%+@:=?*"

        fun capitalizeWord(word: String): String {
            if (word.isEmpty()) return word
            return word[0].uppercase(Locale.ROOT) + word.substring(1)
        }

        fun parseWordlist(rawText: String): List<String> =
            rawText.lineSequence()
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .toList()
    }
}
