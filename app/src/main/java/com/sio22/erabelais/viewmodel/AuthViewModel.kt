
package com.sio22.erabelais.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sio22.erabelais.modele.LoginRequest
import com.sio22.erabelais.modele.LoginResponse
import com.sio22.erabelais.modele.Utilisateur
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json

class AuthViewModel : ViewModel() {

    private val httpClient by lazy {
        HttpClient(CIO) {
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                    isLenient = true
                })
            }
        }
    }

    var estConnecte by mutableStateOf(false)
        private set

    var messageErreur by mutableStateOf<String?>(null)
        private set

    var utilisateurConnecte by mutableStateOf<Utilisateur?>(null)
        private set

    // --- NOUVEAUTÉ JWT : Stockage du jeton en mémoire ---
    var tokenJwt by mutableStateOf<String?>(null)
        private set

    fun authentifier(identifiantSaisi: String, mdpSaisi: String) {
        viewModelScope.launch {
            try {
                // On cible la nouvelle route login_jwt
                val response: LoginResponse = httpClient.post("http://10.0.2.2:8080/login_jwt") {
                    contentType(ContentType.Application.Json)
                    setBody(LoginRequest(identifiantSaisi, mdpSaisi))
                }.body()

                if (response.success) {
                    estConnecte = true
                    utilisateurConnecte = response.utilisateur

                    // --- NOUVEAUTÉ JWT : On récupère et stocke le token reçu du serveur ---
                    tokenJwt = response.token

                    // On met à jour la variable partagée pour le ProduitViewModel
                    tokenPartage = response.token

                    messageErreur = null
                } else {
                    estConnecte = false
                    messageErreur = response.message
                }
            } catch (e: Exception) {
                estConnecte = false
                messageErreur = "Erreur de connexion au serveur"
            }
        }
    }

    fun deconnecter() {
        estConnecte = false
        utilisateurConnecte = null
        tokenJwt = null // On oublie le token lors de la déconnexion
        tokenPartage = null // idem pour le token 'global' !
    }

    // --- Stockage partagé en mémoire pour les requêtes réseau (dans ProduitViewModel) ---
    companion object {
        var tokenPartage: String? = null
            private set
    }
}
