package com.tauana.adotegatos.ui.navegacao

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.tauana.adotegatos.ui.GatosViewModel
import com.tauana.adotegatos.ui.telas.TelaComoAdotar
import com.tauana.adotegatos.ui.telas.TelaFicha
import com.tauana.adotegatos.ui.telas.TelaLista

/**
 * Raiz da navegação: a pilha de telas e o ViewModel compartilhado.
 * O ViewModel é criado no escopo da Activity, então as três telas enxergam o mesmo estado.
 */
@Composable
fun AppNavegacao() {
    val contexto = LocalContext.current
    val viewModel: GatosViewModel = viewModel(factory = GatosViewModel.fabrica(contexto))
    val estado by viewModel.estado.collectAsState()
    val pilha = rememberNavBackStack(Lista)

    NavDisplay(
        backStack = pilha,
        onBack = { pilha.removeLastOrNull() },
        entryProvider = entryProvider {
            entry<Lista> {
                TelaLista(
                    estado = estado,
                    aoBuscar = viewModel::atualizarBusca,
                    aoTentarNovamente = viewModel::carregar,
                    aoAbrirFicha = { id -> pilha.add(Ficha(id)) },
                    aoAbrirComoAdotar = { pilha.add(ComoAdotar) },
                )
            }
            entry<Ficha> { ficha ->
                TelaFicha(
                    estado = estado,
                    id = ficha.id,
                    aoVoltar = { pilha.removeLastOrNull() },
                    aoTentarNovamente = viewModel::carregar,
                    aoAvancarEtapa = viewModel::avancarEtapa,
                    aoVoltarEtapa = viewModel::voltarEtapa,
                )
            }
            entry<ComoAdotar> {
                TelaComoAdotar(aoVoltar = { pilha.removeLastOrNull() })
            }
        },
    )
}
