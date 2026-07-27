package com.example.calculator

object SetCalculatorEngine {

    /**
     * Calculates 2D Result from SET Index string (e.g. "1384.52" -> "42")
     * Standard Formula:
     * First Digit = Last digit of SET Index integer part (before decimal)
     * Second Digit = Last digit of SET Index decimal part (after decimal)
     */
    fun calculate2D(setIndexStr: String): String {
        val cleanInput = setIndexStr.trim().replace(",", "")
        if (cleanInput.isBlank()) return "--"

        val parts = cleanInput.split(".")
        val integerPart = parts.getOrNull(0)?.filter { it.isDigit() } ?: ""
        val decimalPart = parts.getOrNull(1)?.filter { it.isDigit() } ?: ""

        if (integerPart.isEmpty() || decimalPart.isEmpty()) return "--"

        val firstDigit = integerPart.last()
        val secondDigit = decimalPart.last()

        return "$firstDigit$secondDigit"
    }

    /**
     * Calculates Modern Number from SET Index and SET Value
     */
    fun calculateModern(setIndexStr: String, setValueStr: String): String {
        val cleanSet = setIndexStr.trim().replace(",", "")
        val cleanVal = setValueStr.trim().replace(",", "")

        val setParts = cleanSet.split(".")
        val valParts = cleanVal.split(".")

        val setDec = setParts.getOrNull(1)?.filter { it.isDigit() } ?: ""
        val valInt = valParts.getOrNull(0)?.filter { it.isDigit() } ?: ""
        val valDec = valParts.getOrNull(1)?.filter { it.isDigit() } ?: ""

        if (setDec.length >= 2 && valDec.length >= 1 && valInt.isNotEmpty()) {
            val d1 = (setDec[0].digitToInt() + valInt.last().digitToInt()) % 10
            val d2 = valDec.last().digitToInt()
            return "$d1$d2"
        }

        return "--"
    }

    /**
     * Calculates Internet Number variation
     */
    fun calculateInternet(setIndexStr: String): String {
        val cleanSet = setIndexStr.trim().replace(",", "")
        val setParts = cleanSet.split(".")
        val setInt = setParts.getOrNull(0)?.filter { it.isDigit() } ?: ""
        val setDec = setParts.getOrNull(1)?.filter { it.isDigit() } ?: ""

        if (setInt.length >= 2 && setDec.isNotEmpty()) {
            val d1 = setInt[setInt.length - 2]
            val d2 = setDec.first()
            return "$d1$d2"
        }
        return "--"
    }

    /**
     * Calculates sum of 2D digits (e.g. "42" -> 4+2 = 6)
     */
    fun calculateSum(twod: String): Int {
        if (twod.length == 2 && twod[0].isDigit() && twod[1].isDigit()) {
            return twod[0].digitToInt() + twod[1].digitToInt()
        }
        return -1
    }

    /**
     * Calculates Odd/Even status (e.g. "မ/စ" or "Odd/Even")
     */
    fun getOddEvenLabel(twod: String): String {
        if (twod.length != 2 || !twod.all { it.isDigit() }) return "မသိပါ"
        val d1 = twod[0].digitToInt()
        val d2 = twod[1].digitToInt()

        val label1 = if (d1 % 2 != 0) "မ (Odd)" else "စ (Even)"
        val label2 = if (d2 % 2 != 0) "မ (Odd)" else "စ (Even)"

        return "$label1 - $label2"
    }

    /**
     * Calculates High/Low status
     * Digits 0-4 = Low (ငယ်), 5-9 = High (ကြီး)
     */
    fun getHighLowLabel(twod: String): String {
        if (twod.length != 2 || !twod.all { it.isDigit() }) return "မသိပါ"
        val d1 = twod[0].digitToInt()
        val d2 = twod[1].digitToInt()

        val label1 = if (d1 >= 5) "ကြီး (High)" else "ငယ် (Low)"
        val label2 = if (d2 >= 5) "ကြီး (High)" else "ငယ် (Low)"

        return "$label1 / $label2"
    }
}
