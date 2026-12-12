package com.tauana.adotegatos.ui.telas

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.tauana.adotegatos.R
import com.tauana.adotegatos.data.GatoAdocao
import com.tauana.adotegatos.data.idadePorExtenso
import com.tauana.adotegatos.ui.EstadoGatos
import com.tauana.adotegatos.ui.componentes.CartaoSecao
import com.tauana.adotegatos.ui.componentes.Etiqueta
import com.tauana.adotegatos.ui.componentes.EstadoCarregando
import com.tauana.adotegatos.ui.componentes.EstadoErro
import com.tauana.adotegatos.ui.componentes.EstadoVazio
import com.tauana.adotegatos.ui.theme.FonteMono
import com.tauana.adotegatos.ui.theme.Fundo

/**
 * Tela 2: ficha de um gato, com história, etapa do processo de adoção e detalhes.
 * Se o estado ainda não é Pronto, mostra carregamento ou erro no lugar do conteúdo.
 */
@Composable
fun TelaFicha(
    estado: EstadoGatos,
    id: String,
    aoVoltar: () -> Unit,
    aoTentarNovamente: () -> Unit,
    aoAvancarEtapa: (String) -> Unit,
    aoVoltarEtapa: (String) -> Unit,
) {
    val gato = (estado as? EstadoGatos.Pronto)?.gatos?.find { it.id == id }

    Box(modifier = Modifier.fillMaxSize()) {
        when {
            gato != null -> ConteudoFicha(
                gato = gato,
                aoAvancarEtapa = { aoAvancarEtapa(gato.id) },
                aoVoltarEtapa = { aoVoltarEtapa(gato.id) },
            )

            estado is EstadoGatos.Erro -> EstadoErro(
                aoTentarNovamente = aoTentarNovamente,
                modifier = Modifier.align(Alignment.Center),
            )

            estado is EstadoGatos.Pronto -> EstadoVazio(
                mensagem = stringResource(R.string.gato_nao_encontrado),
                modifier = Modifier.align(Alignment.Center),
            )

            else -> EstadoCarregando(Modifier.align(Alignment.Center))
        }

        BotaoVoltar(
            aoVoltar = aoVoltar,
            modifier = Modifier.align(Alignment.TopStart),
        )
    }
}

@Composable
private fun BotaoVoltar(aoVoltar: () -> Unit, modifier: Modifier = Modifier) {
    IconButton(
        onClick = aoVoltar,
        modifier = modifier
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(8.dp),
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_seta_esquerda),
            contentDescription = stringResource(R.string.voltar),
            tint = MaterialTheme.colorScheme.onBackground,
        )
    }
}

@Composable
private fun ConteudoFicha(
    gato: GatoAdocao,
    aoAvancarEtapa: () -> Unit,
    aoVoltarEtapa: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        CabecalhoFicha(gato)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            CartaoSecao(titulo = stringResource(R.string.titulo_sobre)) {
                Text(
                    text = gato.historia,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            CartaoSecao(titulo = stringResource(R.string.processo_adocao)) {
                ProcessoAdocao(
                    gato = gato,
                    aoAvancarEtapa = aoAvancarEtapa,
                    aoVoltarEtapa = aoVoltarEtapa,
                )
            }

            CartaoSecao(titulo = stringResource(R.string.detalhes)) {
                DetalhesGato(gato)
            }
        }
    }
}

/** Foto de fundo com degradê e, por cima, nome e etiquetas. Campos opcionais caem no padrão. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CabecalhoFicha(gato: GatoAdocao) {
    val contexto = LocalContext.current
    val etiquetas = listOfNotNull(
        stringResource(if (gato.ehFilhote) R.string.filhote else R.string.adulto),
        gato.sexo,
        contexto.idadePorExtenso(gato.idadeMeses),
        gato.porte,
        if (gato.castrado) stringResource(R.string.castrado) else null,
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(350.dp),
    ) {
        Image(
            painter = painterResource(gato.foto ?: R.drawable.gato_sem_foto),
            contentDescription = stringResource(R.string.foto_do_gato, gato.nome),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(Brush.verticalGradient(0f to Color.Transparent, 1f to Fundo)),
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = gato.nome,
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                etiquetas.forEach { texto -> Etiqueta(texto) }
            }
        }
    }
}

/** Etapa atual, barra de progresso e botões para voltar ou avançar. Os botões desligam nos limites. */
@Composable
private fun ProcessoAdocao(
    gato: GatoAdocao,
    aoAvancarEtapa: () -> Unit,
    aoVoltarEtapa: () -> Unit,
) {
    val nomesDasEtapas = stringArrayResource(R.array.etapas_adocao)

    Text(
        text = nomesDasEtapas[gato.etapaDoProcesso],
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.etapa, gato.etapaDoProcesso, GatoAdocao.QTD_ETAPAS),
            style = MaterialTheme.typography.labelMedium.copy(fontFamily = FonteMono),
            modifier = Modifier.weight(1f),
        )
        Text(
            text = stringResource(R.string.porcentagem, gato.percentualConcluido),
            style = MaterialTheme.typography.labelMedium.copy(fontFamily = FonteMono),
        )
    }
    LinearProgressIndicator(
        progress = { gato.percentualConcluido / 100f },
        modifier = Modifier.fillMaxWidth(),
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FilledIconButton(
            onClick = aoVoltarEtapa,
            enabled = gato.podeVoltar,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_seta_esquerda),
                contentDescription = stringResource(R.string.etapa_anterior_button),
            )
        }
        Spacer(Modifier.width(24.dp))
        FilledIconButton(
            onClick = aoAvancarEtapa,
            enabled = gato.podeAvancar,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_seta_direita),
                contentDescription = stringResource(R.string.proxima_etapa_button),
            )
        }
    }
}

/** Ficha de detalhes. Valores ausentes aparecem como "Não informado". */
@Composable
private fun DetalhesGato(gato: GatoAdocao) {
    val naoInformado = stringResource(R.string.nao_informado)
    val pesoTexto = gato.pesoGramas?.let { stringResource(R.string.peso_gramas, it) } ?: naoInformado
    val temperamentoTexto = gato.temperamento.joinToString(", ").ifEmpty { naoInformado }

    LinhaDetalhe(stringResource(R.string.sexo), gato.sexo)
    LinhaDetalhe(stringResource(R.string.porte), gato.porte)
    LinhaDetalhe(stringResource(R.string.peso), pesoTexto)
    LinhaDetalhe(stringResource(R.string.resgatado_em), gato.resgatadoEm ?: naoInformado)
    LinhaDetalhe(stringResource(R.string.temperamento), temperamentoTexto)
}

@Composable
private fun LinhaDetalhe(rotulo: String, valor: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = rotulo,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
        )
        Text(
            text = valor,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.End,
            modifier = Modifier
                .weight(1f)
                .padding(start = 16.dp),
        )
    }
}
