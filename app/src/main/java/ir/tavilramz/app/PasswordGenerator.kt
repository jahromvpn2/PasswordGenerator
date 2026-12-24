package ir.tavilramz.app

import java.security.SecureRandom

/** Random password generation plus entropy / strength math. */
object PasswordGenerator {

    const val MIN_LENGTH = 4
    const val MAX_LENGTH = 64
    private const val SYMBOLS = "!@#$%^&*()-_=+[]{};:,.?/"

    private val UPPER = ('A'..'Z').toList()
    private val LOWER = ('a'..'z').toList()
    private val DIGITS = ('0'..'9').toList()

    enum class Strength { WEAK, MEDIUM, STRONG, VERY_STRONG }

    /**
     * Generates a password with SecureRandom. One character of every selected
     * class is guaranteed, then the rest are drawn from the full pool and the
     * result is shuffled (Fisher-Yates) so class positions are unpredictable.
     */
    fun generate(
        length: Int,
        useUpper: Boolean,
        useLower: Boolean,
        useDigits: Boolean,
        useSymbols: Boolean
    ): String {
        val classes = buildList {
            if (useUpper) add(UPPER)
            if (useLower) add(LOWER)
            if (useDigits) add(DIGITS)
            if (useSymbols) add(SYMBOLS.toList())
        }
        if (classes.isEmpty()) return ""

        val pool = classes.flatten()
        val safeLength = length.coerceIn(MIN_LENGTH, MAX_LENGTH)
        val rnd = SecureRandom()
        val chars = CharArray(safeLength)

        // Guarantee at least one character from each selected class.
        var i = 0
        for (c in classes) {
            if (i >= safeLength) break
            chars[i] = c[rnd.nextInt(c.size)]
            i++
        }
        // Fill the rest from the whole pool.
        while (i < safeLength) {
            chars[i] = pool[rnd.nextInt(pool.size)]
            i++
        }
        // Fisher-Yates shuffle.
        for (j in chars.indices.reversed()) {
            val k = rnd.nextInt(j + 1)
            val tmp = chars[j]
            chars[j] = chars[k]
            chars[k] = tmp
        }
        return String(chars)
    }

    /** Estimated entropy: length * log2(pool size). */
    fun entropyBits(
        length: Int,
        useUpper: Boolean,
        useLower: Boolean,
        useDigits: Boolean,
        useSymbols: Boolean
    ): Int {
        var size = 0
        if (useUpper) size += 26
        if (useLower) size += 26
        if (useDigits) size += 10
        if (useSymbols) size += 24
        if (length <= 0 || size == 0) return 0
        return (length * kotlin.math.log2(size.toDouble())).toInt()
    }

    fun strengthOf(bits: Int): Strength = when {
        bits >= 90 -> Strength.VERY_STRONG
        bits >= 60 -> Strength.STRONG
        bits >= 40 -> Strength.MEDIUM
        else -> Strength.WEAK
    }
}
