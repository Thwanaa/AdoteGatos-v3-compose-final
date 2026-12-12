package com.tauana.adotegatos.data

import android.content.Context
import androidx.annotation.DrawableRes
import com.tauana.adotegatos.R

/**
 * Modelo de um gato disponível para adoção, usado pela interface.
 * Para "alterar" a etapa do processo, cria-se uma cópia com copy().
 */
data class GatoAdocao(
    val id: String,
    val nome: String,
    val historia: String,
    val sexo: String,
    val porte: String,
    val idadeMeses: Int,
    val castrado: Boolean,
    val temperamento: List<String>,
    val resgatadoEm: String? = null,       // opcional: nem todo gato tem a data registrada
    val pesoGramas: Int? = null,           // opcional: nem todo gato foi pesado
    @DrawableRes val foto: Int? = null,    // opcional: nem todo gato tem foto
    val etapaDoProcesso: Int = 0,          // 0 = processo não iniciado
) {
    init {
        require(idadeMeses >= 0) { "idadeMeses não pode ser negativa" }
        require(etapaDoProcesso in 0..QTD_ETAPAS) { "etapaDoProcesso deve estar entre 0 e $QTD_ETAPAS" }
    }

    val ehFilhote: Boolean
        get() = idadeMeses < 12

    val percentualConcluido: Int
        get() = etapaDoProcesso * 100 / QTD_ETAPAS

    val podeVoltar: Boolean
        get() = etapaDoProcesso > 0

    val podeAvancar: Boolean
        get() = etapaDoProcesso < QTD_ETAPAS

    /** Devolve uma cópia na etapa anterior, ou null se já está no início. */
    fun voltarEtapa(): GatoAdocao? = if (podeVoltar) copy(etapaDoProcesso = etapaDoProcesso - 1) else null

    /** Devolve uma cópia na próxima etapa, ou null se a adoção já foi concluída. */
    fun avancarEtapa(): GatoAdocao? = if (podeAvancar) copy(etapaDoProcesso = etapaDoProcesso + 1) else null

    companion object {
        const val QTD_ETAPAS = 4
    }
}

/** "4 meses", "1 ano", "3 anos"... */
fun Context.idadePorExtenso(idadeMeses: Int): String =
    if (idadeMeses < 12) {
        resources.getQuantityString(R.plurals.idade_meses, idadeMeses, idadeMeses)
    } else {
        val anos = idadeMeses / 12
        resources.getQuantityString(R.plurals.idade_anos, anos, anos)
    }
