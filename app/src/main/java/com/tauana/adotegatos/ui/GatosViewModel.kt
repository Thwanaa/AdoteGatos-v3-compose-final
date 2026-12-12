package com.tauana.adotegatos.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.tauana.adotegatos.data.GatoAdocao
import com.tauana.adotegatos.data.GatosRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Estados possíveis da lista de gatos. A interface só lê estes estados e nunca os altera diretamente. */
sealed interface EstadoGatos {
    /** Carregamento em andamento. */
    data object Carregando : EstadoGatos

    /** Falha ao carregar. O motivo técnico não é exibido nem registrado em log. */
    data object Erro : EstadoGatos

    /** Lista carregada. [busca] filtra pelo nome; vazia significa "sem filtro". */
    data class Pronto(
        val gatos: List<GatoAdocao>,
        val busca: String = "",
    ) : EstadoGatos {
        val gatosVisiveis: List<GatoAdocao>
            get() = if (busca.isBlank()) {
                gatos
            } else {
                gatos.filter { it.nome.contains(busca.trim(), ignoreCase = true) }
            }
    }
}

/** Guarda o estado das telas e responde às ações do usuário. Sobrevive a rotações de tela. */
class GatosViewModel(private val repositorio: GatosRepository) : ViewModel() {

    private val _estado = MutableStateFlow<EstadoGatos>(EstadoGatos.Carregando)
    val estado: StateFlow<EstadoGatos> = _estado.asStateFlow()

    init {
        carregar()
    }

    /** Dispara a leitura assíncrona dos gatos. Usado na primeira abertura e no "Tentar novamente". */
    fun carregar() {
        _estado.value = EstadoGatos.Carregando
        viewModelScope.launch {
            _estado.value = try {
                EstadoGatos.Pronto(gatos = repositorio.carregarGatos())
            } catch (cancelamento: CancellationException) {
                throw cancelamento
            } catch (erro: Exception) {
                EstadoGatos.Erro
            }
        }
    }

    fun atualizarBusca(texto: String) {
        _estado.update { atual ->
            if (atual is EstadoGatos.Pronto) atual.copy(busca = texto) else atual
        }
    }

    fun avancarEtapa(id: String) = alterarEtapa(id) { it.avancarEtapa() }

    fun voltarEtapa(id: String) = alterarEtapa(id) { it.voltarEtapa() }

    /** Troca o gato pela cópia na nova etapa. Se a mudança não for possível, mantém o gato como está. */
    private fun alterarEtapa(id: String, mudanca: (GatoAdocao) -> GatoAdocao?) {
        _estado.update { atual ->
            if (atual !is EstadoGatos.Pronto) {
                atual
            } else {
                atual.copy(
                    gatos = atual.gatos.map { gato ->
                        if (gato.id == id) mudanca(gato) ?: gato else gato
                    }
                )
            }
        }
    }

    companion object {
        /** Fábrica para criar o ViewModel com o repositório, sem depender de injeção de dependência. */
        fun fabrica(contexto: Context): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    GatosViewModel(GatosRepository(contexto.applicationContext)) as T
            }
    }
}
