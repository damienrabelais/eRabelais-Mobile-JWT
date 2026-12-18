package com.sio22.erabelais.modele

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Produit(
    val reference: String,
    val libelle: String,
    @SerialName("prixht") val prixHt: Double,
    @SerialName("quantiteenstock") val quantiteEnStock: Int,
    val image: String
)