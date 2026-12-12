package com.tauana.adotegatos.data

import android.content.Context
import androidx.annotation.DrawableRes
import com.tauana.adotegatos.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

/** Formato do JSON em res/raw/gatos.json. Os nomes dos campos batem com as chaves do arquivo. */
@Serializable
data class GatoDto(
    val id: String,
    val nome: String,
    val historia: String,
    val sexo: String,
    val porte: String,
    val idadeMeses: Int,
    val castrado: Boolean,
    val temperamento: List<String> = emptyList(),
    val resgatadoEm: String? = null,
    val pesoGramas: Int? = null,
    val foto: String? = null,              // nome do drawable, ex.: "gato_mel"
    val etapaDoProcesso: Int = 0,
)

/**
 * Carrega a lista de gatos do arquivo JSON empacotado no app.
 * A leitura e a desserialização rodam em Dispatchers.IO, fora da thread principal.
 */
class GatosRepository(private val contexto: Context) {

    private val json = Json { ignoreUnknownKeys = true }

    /** Lança exceção se o arquivo não existir ou o JSON estiver inválido; quem chama trata o erro. */
    suspend fun carregarGatos(): List<GatoAdocao> {
        // Simula a latência de uma API. Troque pela chamada real quando houver servidor.
        delay(LATENCIA_SIMULADA_MS)
        return withContext(Dispatchers.IO) {
            val texto = contexto.resources
                .openRawResource(R.raw.gatos)
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() }
            json.decodeFromString<List<GatoDto>>(texto).map { it.paraModelo() }
        }
    }

    private companion object {
        const val LATENCIA_SIMULADA_MS = 600L
    }
}

private fun GatoDto.paraModelo(): GatoAdocao = GatoAdocao(
    id = id,
    nome = nome,
    historia = historia,
    sexo = sexo,
    porte = porte,
    idadeMeses = idadeMeses,
    castrado = castrado,
    temperamento = temperamento,
    resgatadoEm = resgatadoEm,
    pesoGramas = pesoGramas,
    foto = fotoPorNome(foto),
    etapaDoProcesso = etapaDoProcesso,
)

/** Converte o nome do drawable (vindo do JSON) no id de recurso. Nome desconhecido ou nulo vira null. */
@DrawableRes
private fun fotoPorNome(nome: String?): Int? = when (nome) {
    "gato_mel" -> R.drawable.gato_mel
    "gato_luna" -> R.drawable.gato_luna
    "gato_nino" -> R.drawable.gato_nino
    "gato_mia" -> R.drawable.gato_mia
    "gato_fred" -> R.drawable.gato_fred
    "gato_amora" -> R.drawable.gato_amora
    else -> null
}
