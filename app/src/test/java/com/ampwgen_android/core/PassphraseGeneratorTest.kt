package com.ampwgen_android.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class PassphraseGeneratorTest {

    private val words: List<String> by lazy {
        val rawFile = File("src/main/res/raw/wordlist.txt")
        assertTrue("wordlist.txt must exist at ${rawFile.absolutePath}", rawFile.exists())
        PassphraseGenerator.parseWordlist(rawFile.readText())
    }

    private val generator: PassphraseGenerator by lazy {
        PassphraseGenerator(words)
    }

    @Test
    fun wordlistHasExactly7776UniqueWords() {
        assertEquals(7776, words.size)
        assertEquals(7776, words.toSet().size)
    }

    @Test
    fun pickSeparatorHandlesAllModesAndFallback() {
        PassphraseGenerator.SEPARATORS.forEach { sep ->
            assertEquals(sep, generator.pickSeparator(sep))
        }
        repeat(100) {
            val picked = generator.pickSeparator(PassphraseGenerator.RANDOM_MODE)
            assertTrue("Unexpected random separator: $picked", picked in PassphraseGenerator.SEPARATORS)
        }
        assertEquals("-", generator.pickSeparator("invalid"))
        assertEquals("-", generator.pickSeparator(""))
    }

    @Test
    fun generateMatchesExactFormatAcrossAllWordCounts() {
        val tailPattern = Regex("^(.+?)(\\d{4})([!#%+@:=?*]{3})$")
        val validCapitalizedWords = words.map { PassphraseGenerator.capitalizeWord(it) }.toSet()

        for (count in 1..6) {
            repeat(200) {
                val pw = generator.generate(count, "=")
                val match = tailPattern.matchEntire(pw)
                assertTrue("Passphrase '$pw' did not match expected format", match != null)
                val (wordPart, digitsPart, symbolsPart) = match!!.destructured

                val splitWords = wordPart.split("=")
                assertEquals(count, splitWords.size)
                assertTrue("All words must come from wordlist: $splitWords", splitWords.all { it in validCapitalizedWords })

                val number = digitsPart.toInt()
                assertTrue("Digits $number out of range 1000..9999", number in 1000..9999)
                assertEquals(3, symbolsPart.length)
                assertTrue(symbolsPart.all { it in PassphraseGenerator.SYMBOLS })
            }
        }
    }

    @Test
    fun generateClampsOutOfBoundsWordCounts() {
        val tooLow = generator.generate(0, "-")
        val tooHigh = generator.generate(99, "-")

        val lowWords = tooLow.dropLast(7).split("-")
        val highWords = tooHigh.dropLast(7).split("-")

        assertEquals(PassphraseGenerator.MIN_WORDS, lowWords.size)
        assertEquals(PassphraseGenerator.MAX_WORDS, highWords.size)
    }
}
