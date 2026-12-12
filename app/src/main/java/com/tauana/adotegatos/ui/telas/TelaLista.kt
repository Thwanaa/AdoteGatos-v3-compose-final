package com.tauana.adotegatos.ui.telas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.tauana.adotegatos.R
import com.tauana.adotegatos.ui.EstadoGatos
import com.tauana.adotegatos.ui.componentes.CartaoGato
import com.tauana.adotegatos.ui.componentes.EstadoCarregando
import com.tauana.adotegatos.ui.componentes.EstadoErro
import com.tauana.adotegatos.ui.componentes.EstadoVazio

/** Tela 1: lista de gatos com busca. Mostra carregamento, erro, lista vazia ou a lista. */
@Composable
fun TelaLista(
    estado: EstadoGatos,
    aoBuscar: (String) -> Unit,
    aoTentarNovamente: () -> Unit,
    aoAbrirFicha: (String) -> Unit,
    aoAbrirComoAdotar: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = stringResource(R.string.home_subtitulo),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                )
            }
            TextButton(onClick = aoAbrirComoAdotar) {
                Text(stringResource(R.string.como_adotar))
            }
        }

        when (estado) {
            EstadoGatos.Carregando -> EstadoCarregando(Modifier.weight(1f))

            EstadoGatos.Erro -> EstadoErro(
                aoTentarNovamente = aoTentarNovamente,
                modifier = Modifier.weight(1f),
            )

            is EstadoGatos.Pronto -> {
                OutlinedTextField(
                    value = estado.busca,
                    onValueChange = aoBuscar,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text(stringResource(R.string.buscar_gato)) },
                )

                if (estado.gatosVisiveis.isEmpty()) {
                    // Duas situações diferentes: abrigo sem gatos, ou busca sem resultado.
                    val mensagem = if (estado.gatos.isEmpty()) {
                        stringResource(R.string.nenhum_gato_disponivel)
                    } else {
                        stringResource(R.string.nenhum_gato_encontrado)
                    }
                    EstadoVazio(mensagem = mensagem, modifier = Modifier.weight(1f))
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 16.dp),
                    ) {
                        items(items = estado.gatosVisiveis, key = { it.id }) { gato ->
                            CartaoGato(
                                gato = gato,
                                aoClicar = { aoAbrirFicha(gato.id) },
                            )
                        }
                    }
                }
            }
        }
    }
}
