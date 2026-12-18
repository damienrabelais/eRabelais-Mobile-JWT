package com.sio22.erabelais.modele

import kotlinx.serialization.Serializable

/*
LoginRequest et LoginResponse ne sont pas des entités métiers persistantes
comme Utilisateur ou Produit. Ce sont des DTO (Data Transfer Objects),
c'est-à-dire des objets techniques créés uniquement pour
le transport des données vers et depuis l'API.
D'ou le nom du modèle !
*/

@Serializable
data class LoginRequest(
    val identifiant: String,
    val motdepasse: String
)

@Serializable
data class LoginResponse(
    val success: Boolean,
    val message: String,
    val token: String? = null, // <-- Ajout property pour prise en charge token JWT
    val utilisateur: Utilisateur?
)