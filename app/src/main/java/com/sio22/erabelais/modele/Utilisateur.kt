package com.sio22.erabelais.modele
import kotlinx.serialization.Serializable

@Serializable
data class Utilisateur(
    val numero: Int,
    val identifiant: String,
    val profil: String
)