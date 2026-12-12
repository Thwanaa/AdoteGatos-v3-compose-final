package com.tauana.adotegatos

import com.tauana.adotegatos.data.GatoAdocao
import com.tauana.adotegatos.ui.EstadoGatos
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GatoAdocaoTest {

    private fun gato(nome: String, etapa: Int = 0) = GatoAdocao(
        id = nome.lowercase(),
        nome = nome,
        historia = "",
        sexo = "Fêmea",
        porte = "Pequeno",
        idadeMeses = 4,
        castrado = false,
        temperamento = emptyList(),
        etapaDoProcesso = etapa,
    )

    @Test
    fun avancarEtapa_naoPassaDoLimite() {
        val ultima = gato("Fred", etapa = GatoAdocao.QTD_ETAPAS)
        assertNull(ultima.avancarEtapa())
        assertEquals(GatoAdocao.QTD_ETAPAS - 1, ultima.voltarEtapa()!!.etapaDoProcesso)
    }

    @Test
    fun voltarEtapa_naoVaiAbaixoDeZero() {
        val inicio = gato("Mel", etapa = 0)
        assertNull(inicio.voltarEtapa())
        assertEquals(1, inicio.avancarEtapa()!!.etapaDoProcesso)
    }

    @Test
    fun percentualConcluido_acompanhaAEtapa() {
        assertEquals(0, gato("Mel", etapa = 0).percentualConcluido)
        assertEquals(50, gato("Mia", etapa = 2).percentualConcluido)
        assertEquals(100, gato("Ana", etapa = GatoAdocao.QTD_ETAPAS).percentualConcluido)
    }

    @Test
    fun filhote_valeAteOsDozeMeses() {
        assertTrue(gato("Pipoca").copy(idadeMeses = 1).ehFilhote)
        assertFalse(gato("Luna").copy(idadeMeses = 24).ehFilhote)
    }

    @Test
    fun busca_ignoraMaiusculasEEspacos() {
        val estado = EstadoGatos.Pronto(
            gatos = listOf(gato("Mel"), gato("Luna"), gato("Nino")),
            busca = "  lun ",
        )
        assertEquals(listOf("Luna"), estado.gatosVisiveis.map { it.nome })
    }

    @Test
    fun busca_vaziaMostraTodos() {
        val estado = EstadoGatos.Pronto(gatos = listOf(gato("Mel"), gato("Luna")))
        assertEquals(2, estado.gatosVisiveis.size)
    }

    @Test
    fun busca_semResultadoDeixaListaVazia() {
        val estado = EstadoGatos.Pronto(gatos = listOf(gato("Mel")), busca = "xyz")
        assertTrue(estado.gatosVisiveis.isEmpty())
    }
}
