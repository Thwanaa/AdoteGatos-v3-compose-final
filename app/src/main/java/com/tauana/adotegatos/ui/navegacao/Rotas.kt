package com.tauana.adotegatos.ui.navegacao

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/** Tela 1: lista de gatos. É a tela inicial. */
@Serializable
data object Lista : NavKey

/** Tela 2: ficha de um gato, identificado pelo id. */
@Serializable
data class Ficha(val id: String) : NavKey

/** Tela 3: explica as etapas do processo de adoção. */
@Serializable
data object ComoAdotar : NavKey
