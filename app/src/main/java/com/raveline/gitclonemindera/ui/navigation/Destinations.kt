package com.raveline.gitclonemindera.ui.navigation

import kotlinx.serialization.Serializable

sealed interface Destination {

    @Serializable
    data object Splash : Destination

    @Serializable
    data object Repositories : Destination

    @Serializable
    data class Details(val repoId: Long) : Destination
}
