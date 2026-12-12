package com.tauana.adotegatos.ui.componentes

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.tauana.adotegatos.R
import com.tauana.adotegatos.data.GatoAdocao
import com.tauana.adotegatos.data.idadePorExtenso
import com.tauana.adotegatos.ui.theme.FonteMono
import com.tauana.adotegatos.ui.theme.FundoEtiqueta

/** Pequena etiqueta com borda laranja, usada para faixa etária, sexo, porte e temperamento. */
@Composable
fun Etiqueta(texto: String, modifier: Modifier = Modifier) {
    val forma = RoundedCornerShape(13.dp)
    Text(
        text = texto,
        style = MaterialTheme.typography.labelMedium.copy(fontFamily = FonteMono),
        color = MaterialTheme.colorScheme.onSurface,
        modifier = modifier
            .clip(forma)
            .background(FundoEtiqueta)
            .border(1.dp, MaterialTheme.colorScheme.primary, forma)
            .padding(horizontal = 12.dp, vertical = 4.dp),
    )
}

/** Cartão com título em destaque e conteúdo livre. */
@Composable
fun CartaoSecao(
    titulo: String,
    modifier: Modifier = Modifier,
    conteudo: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = titulo,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary,
        )
        conteudo()
    }
}

/** Item da lista: foto, nome, faixa etária e idade. Sem foto, usa a ilustração padrão. */
@Composable
fun CartaoGato(
    gato: GatoAdocao,
    aoClicar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val contexto = LocalContext.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = aoClicar)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(gato.foto ?: R.drawable.gato_sem_foto),
            contentDescription = stringResource(R.string.foto_do_gato, gato.nome),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(width = 80.dp, height = 100.dp)
                .clip(RoundedCornerShape(12.dp)),
        )
        Spacer(Modifier.width(16.dp))
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = gato.nome,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Etiqueta(stringResource(if (gato.ehFilhote) R.string.filhote else R.string.adulto))
                Text(
                    text = contexto.idadePorExtenso(gato.idadeMeses),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}

/** Feedback de carregamento: indicador e texto. */
@Composable
fun EstadoCarregando(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.carregando_gatos),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
        )
    }
}

/** Feedback de erro com botão para tentar de novo. */
@Composable
fun EstadoErro(
    aoTentarNovamente: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = stringResource(R.string.erro_carregar_gatos),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(16.dp))
        Button(onClick = aoTentarNovamente) {
            Text(stringResource(R.string.tentar_novamente))
        }
    }
}

/** Feedback de lista vazia, com a mensagem adequada ao caso (sem gatos ou busca sem resultado). */
@Composable
fun EstadoVazio(
    mensagem: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = mensagem,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
        )
    }
}
