package com.example.lexiapy

import com.example.lexiapy.data.LexiaCalc
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LexiaCalcTest {

    @Test
    fun `honorarios primera instancia porcentaje`() {
        val res = LexiaCalc.calcularHonorarios(100_000_000.0, "1a", "porcentaje")
        assertEquals(5_000_000.0, res.min, 0.01)
        assertEquals(20_000_000.0, res.max, 0.01)
    }

    @Test
    fun `honorarios juicio ejecutivo aplica 70 porciento de primera`() {
        val res = LexiaCalc.calcularHonorarios(100_000_000.0, "ejecutivo", "porcentaje")
        assertEquals(3_500_000.0, res.min, 0.01)
        assertEquals(14_000_000.0, res.max, 0.01)
    }

    @Test
    fun `honorarios jornales no permite montos negativos`() {
        val res = LexiaCalc.calcularHonorarios(-50_000.0, "1a", "mixta")
        assertTrue(res.min >= 0.0)
        assertTrue(res.max >= res.min)
    }

    @Test
    fun `liquidacion laboral detallada coincide con base y calcula preaviso`() {
        val salario = 3_000_000.0
        val base = LexiaCalc.calcularLiquidacion(salario, 5.0)
        val detallada = LexiaCalc.calcularLiquidacionDetallada(salario, 5.0, incluirPreaviso = true)
        assertEquals(base, detallada.totalSinPreaviso, 0.01)
        assertEquals(45, detallada.diasPreaviso)
        assertEquals(4_500_000.0, detallada.preaviso, 0.01)
    }

    @Test
    fun `intereses y multas mtess calculan correctamente`() {
        val interes = LexiaCalc.calcularIntereses(10_000_000.0, 3.0, 30)
        assertEquals(300_000.0, interes.intereses, 0.01)
        assertEquals(10_300_000.0, interes.total, 0.01)

        val multa = LexiaCalc.calcularMulta("Media", "Mediana")
        assertEquals(54, multa.jornales)
        assertEquals(54 * LexiaCalc.JORNAL_MINIMO, multa.monto, 0.01)
    }

    @Test
    fun `anonimizador protege cedula ruc telefono correo empresa y nombre`() {
        val texto = "Juan Pérez C.I. 1.234.567 tel 0981 123 456 RUC 80012345-6 correo test@estudio.com.py de Delta S.A."
        val anon = LexiaCalc.anonimizar(texto)
        assertTrue(anon.contains("[NOMBRE]"))
        assertTrue(anon.contains("[CÉDULA]"))
        assertTrue(anon.contains("[TELÉFONO]"))
        assertTrue(anon.contains("[RUC]"))
        assertTrue(anon.contains("[CORREO]"))
        assertTrue(anon.contains("[EMPRESA]"))
    }
}
