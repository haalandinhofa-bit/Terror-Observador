package com.example.painelff

object Sensi {
    fun gerar(marca: String): List<Pair<String, Int>> {
        var h = 0
        for (c in marca.lowercase()) h = (h * 31 + c.code) % 997
        fun r(o: Int, min: Int) = minOf(100, min + (h * (o + 3)) % (100 - min))
        return listOf(
            "Geral" to r(1, 80), "Red Dot" to r(2, 75), "Mira 2x" to r(3, 70),
            "Mira 4x" to r(4, 65), "AWM" to r(5, 40), "DPI" to 300 + (h % 6) * 50
        )
    }
    fun texto(marca: String) = gerar(marca).joinToString("\n") { "${it.first}: ${it.second}" }
}
