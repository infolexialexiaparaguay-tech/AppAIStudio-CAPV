package com.example.lexiapy.data

import java.text.NumberFormat
import java.util.Locale
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.roundToLong

object LexiaCalc {
    // Jornal mínimo vigente — Res. MTESS N° 670/2026, desde el 01/01/2026.
    const val JORNAL_MINIMO: Double = 117077.0

    fun formatGs(value: Double): String {
        val safe = if (value.isNaN() || value.isInfinite()) 0.0 else value
        val format = NumberFormat.getNumberInstance(Locale("es", "PY"))
        format.maximumFractionDigits = 0
        return "Gs. ${format.format(safe.roundToLong())}"
    }

    data class HonorariosResult(
        val min: Double,
        val max: Double,
        val fundamento: String,
        val jornalesMin: Int,
        val jornalesMax: Int
    )

    fun calcularHonorarios(monto: Double, instancia: String, modalidad: String): HonorariosResult {
        val safeMonto = max(0.0, monto)
        if (modalidad == "porcentaje") {
            val lo = when (instancia) {
                "1a" -> 0.05
                "ejecutivo" -> 0.05 * 0.70
                else -> 0.0125
            }
            val hi = when (instancia) {
                "1a" -> 0.20
                "ejecutivo" -> 0.20 * 0.70
                else -> 0.07
            }
            val fund = when (instancia) {
                "1a" -> "Art. 32 — 5% a 20% en 1ª instancia"
                "ejecutivo" -> "Art. 36 — Juicio Ejecutivo (70% de la escala de 1ª instancia)"
                else -> "Arts. 32 y 33 — 2ª/3ª instancia: 25% a 35% de la 1ª"
            }
            return HonorariosResult(
                min = safeMonto * lo,
                max = safeMonto * hi,
                fundamento = fund,
                jornalesMin = 0,
                jornalesMax = 0
            )
        }
        if (modalidad == "jornales") {
            val jMin = when (instancia) {
                "1a" -> 8
                "ejecutivo" -> 6
                else -> 2
            }
            val jMax = when (instancia) {
                "1a" -> 28
                "ejecutivo" -> 20
                else -> 10
            }
            return HonorariosResult(
                min = jMin * JORNAL_MINIMO,
                max = jMax * JORNAL_MINIMO,
                fundamento = "Arts. 44 y sgtes. — Por jornales mínimos vigentes",
                jornalesMin = jMin,
                jornalesMax = jMax
            )
        }
        val factor = when (instancia) {
            "2a" -> 0.35
            "ejecutivo" -> 0.70
            else -> 1.0
        }
        return HonorariosResult(
            min = (safeMonto * 0.025 + 6 * JORNAL_MINIMO) * factor,
            max = (safeMonto * 0.1 + 16 * JORNAL_MINIMO) * factor,
            fundamento = "Modalidad mixta — Arts. 32 y 44 y sgtes.",
            jornalesMin = 0,
            jornalesMax = 0
        )
    }

    fun calcularLiquidacion(salarioMensual: Double, antiguedadAnios: Double): Double {
        val sal = max(0.0, salarioMensual)
        val anios = max(0.0, antiguedadAnios)
        return sal * anios + sal * 0.5 + sal / 12.0
    }

    data class LiquidacionDetallada(
        val indemnizacion: Double,
        val vacacionesProp: Double,
        val aguinaldoProp: Double,
        val preaviso: Double,
        val diasPreaviso: Int,
        val totalSinPreaviso: Double,
        val totalConPreaviso: Double
    )

    fun calcularLiquidacionDetallada(
        salarioMensual: Double,
        antiguedadAnios: Double,
        incluirPreaviso: Boolean
    ): LiquidacionDetallada {
        val sal = max(0.0, salarioMensual)
        val anios = max(0.0, antiguedadAnios)
        val indemnizacion = sal * anios
        val vacacionesProp = sal * 0.5
        val aguinaldoProp = sal / 12.0
        // Art. 87 Código del Trabajo: 30 (<1a), 45 (1-5a), 60 (5-10a), 90 (>10a) días
        val diasPreaviso = when {
            anios <= 0.0 -> 0
            anios <= 1.0 -> 30
            anios <= 5.0 -> 45
            anios <= 10.0 -> 60
            else -> 90
        }
        val preaviso = if (incluirPreaviso) (sal / 30.0) * diasPreaviso else 0.0
        val totalSinPreaviso = indemnizacion + vacacionesProp + aguinaldoProp
        return LiquidacionDetallada(
            indemnizacion = indemnizacion,
            vacacionesProp = vacacionesProp,
            aguinaldoProp = aguinaldoProp,
            preaviso = preaviso,
            diasPreaviso = diasPreaviso,
            totalSinPreaviso = totalSinPreaviso,
            totalConPreaviso = totalSinPreaviso + preaviso
        )
    }

    data class InteresesResult(
        val intereses: Double,
        val total: Double
    )

    fun calcularIntereses(capital: Double, tasaMensualPct: Double, dias: Int): InteresesResult {
        val safeCapital = max(0.0, capital)
        val safeTasa = max(0.0, tasaMensualPct)
        val safeDias = max(0, dias)
        val intereses = safeCapital * (safeTasa / 100.0) * (safeDias.toDouble() / 30.0)
        return InteresesResult(intereses = intereses, total = safeCapital + intereses)
    }

    data class MultaResult(
        val jornales: Int,
        val monto: Double
    )

    fun calcularMulta(gravedad: String, tamano: String): MultaResult {
        val base = when (gravedad) {
            "Leve" -> 10.0
            "Media" -> 30.0
            else -> 80.0
        }
        val factor = when (tamano) {
            "Pequeña" -> 1.0
            "Mediana" -> 1.8
            else -> 3.0
        }
        val jornales = (base * factor).roundToInt()
        return MultaResult(jornales = jornales, monto = jornales * JORNAL_MINIMO)
    }

    data class PrediccionResult(
        val prob: Int,
        val desde: Int,
        val hasta: Int,
        val lectura: String
    )

    fun calcularPrediccion(fuerza: Double, prueba: Double, precedente: Double): PrediccionResult {
        val f = fuerza.coerceIn(0.0, 100.0)
        val p = prueba.coerceIn(0.0, 100.0)
        val pr = precedente.coerceIn(0.0, 100.0)
        val prob = (f * 0.35 + p * 0.4 + pr * 0.25).roundToInt()
        val desde = max(5, prob - 14)
        val hasta = min(97, prob + 14)
        val lectura = when {
            prob >= 70 -> "Escenario favorable: avanzar con estrategia documentada."
            prob >= 45 -> "Escenario equilibrado: reforzar prueba y precedente antes de decidir."
            else -> "Escenario sensible: evaluar conciliación o fortalecer el caso con más prueba."
        }
        return PrediccionResult(prob = prob, desde = desde, hasta = hasta, lectura = lectura)
    }

    fun anonimizar(texto: String): String {
        var res = texto
        res = res.replace(Regex("\\b\\d{6,9}-\\d\\b"), "[RUC]")
        res = res.replace(Regex("(?:\\+595\\s?|0)9\\d{2}[\\s-]?\\d{3}[\\s-]?\\d{3}\\b"), "[TELÉFONO]")
        res = res.replace(Regex("\\b\\d{1,2}\\.\\d{3}\\.\\d{3}\\b|\\b\\d{6,9}\\b"), "[CÉDULA]")
        res = res.replace(Regex("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}"), "[CORREO]")
        res = res.replace(Regex("\\b[A-ZÁÉÍÓÚÑ][A-Za-záéíóúñ ]+\\s(?:S\\.A\\.|S\\.R\\.L\\.|E\\.A\\.S\\.)"), "[EMPRESA]")
        res = res.replace(Regex("\\b[A-ZÁÉÍÓÚÑ][a-záéíóúñ]+ [A-ZÁÉÍÓÚÑ][a-záéíóúñ]+\\b"), "[NOMBRE]")
        return res
    }
}
