package com.sio22.erabelais.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sio22.erabelais.modele.Produit
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import io.ktor.client.request.setBody
import io.ktor.http.contentType
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders // <-- Import nécessaire pour le header d'autorisation

class ProduitViewModel : ViewModel() {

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

    // --- JWT : fonction d'extension, sur la classe HttpRequestBuilder
    // pour injecter le token ---
    private fun HttpRequestBuilder.injectToken() {
        // On récupère le token stocké lors du login (par exemple via votre AuthViewModel ou une classe partagée)
        val token = AuthViewModel.tokenPartage // tokenPartage : récupéré via le companion object associé à AuthViewModel (nom de la classe!)
        android.util.Log.d("JWT_DEBUG", "Token injecté : $token") // <-- Pour Debug ! -> LogCat
        if (!token.isNullOrEmpty()) {
            header(HttpHeaders.Authorization, "Bearer $token")
        }
    }

    ///// LISTE DES PRODUITS /////
    private val _produits = MutableStateFlow<List<Produit>>(emptyList())
    val produits: StateFlow<List<Produit>> = _produits.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        chargerProduits()
    }

    fun chargerProduits() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                // --- JWT : Ajout de .injectToken() dans la requête GET ---
                val resultat: List<Produit> = httpClient.get("http://10.0.2.2:8080/produits") {
                    injectToken()
                }.body()
                _produits.value = resultat
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }
    ///// FIN : LISTE DES PRODUITS /////

    ///// DETAILS PRODUIT /////
    private val _produitDetail = MutableStateFlow<Produit?>(null)
    val produitDetail: StateFlow<Produit?> = _produitDetail.asStateFlow()

    private val _isLoadingDetail = MutableStateFlow(true)
    val isLoadingDetail: StateFlow<Boolean> = _isLoadingDetail.asStateFlow()

    fun chargerProduitDetail(id: String) {
        viewModelScope.launch {
            _isLoadingDetail.value = true
            try {
                // --- JWT : Ajout de .injectToken() dans la requête GET ---
                val resultat: Produit = httpClient.get("http://10.0.2.2:8080/produits/$id") {
                    injectToken() // appel fonction d'extension ... ! ! !
                }.body()
                _produitDetail.value = resultat
            } catch (e: Exception) {
                e.printStackTrace()
                _produitDetail.value = null
            } finally {
                _isLoadingDetail.value = false
            }
        }
    }
    //// DETAILS PRODUIT - FIN ////

    //// AJOUT PRODUIT ////
    fun ajouterProduit(
        reference: String,
        libelle: String,
        prixHt: Double,
        quantiteEnStock: Int,
        image: String,
    ) {
        viewModelScope.launch {
            try {
                android.util.Log.d("API_DEBUG", "Tentative d'envoi du produit : $reference")
                httpClient.post("http://10.0.2.2:8080/produits") {
                    contentType(ContentType.Application.Json)
                    // --- JWT : Ajout de .injectToken() dans la requête POST ---
                    injectToken()
                    setBody(
                        Produit(
                            reference = reference,
                            libelle = libelle,
                            prixHt = prixHt,
                            quantiteEnStock = quantiteEnStock,
                            image = image
                        )
                    )
                }
                android.util.Log.d("API_DEBUG", "Produit envoyé avec succès !")
            } catch (e: Exception) {
                android.util.Log.e("API_DEBUG", "ERREUR CATCHÉE : ${e.message}", e)
            }
        }
    }
    ///// FIN : AJOUT PRODUIT /////

    ///// MODIFIER PRODUIT /////
    fun modifierProduit(
        id: String,
        reference: String,
        libelle: String,
        prixHt: Double,
        quantiteEnStock: Int,
        image: String,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            try {
                val produitModifie = Produit(
                    reference = reference,
                    libelle = libelle,
                    prixHt = prixHt,
                    quantiteEnStock = quantiteEnStock,
                    image = image
                )
                httpClient.put("http://10.0.2.2:8080/produits/$id") {
                    contentType(ContentType.Application.Json)
                    // --- JWT : Ajout de .injectToken() dans la requête PUT ---
                    injectToken()
                    setBody(produitModifie)
                }
                chargerProduits()
                onSuccess()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    } ///// FIN MODIFIER PRODUIT /////

    //// SUPPRIMER PRODUIT ////
    fun supprimerProduit(
        id: String,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            try {
                httpClient.delete("http://10.0.2.2:8080/produits/$id") {
                    // --- JWT : Ajout de .injectToken() dans la requête DELETE ---
                    injectToken()
                }
                chargerProduits()
                onSuccess()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    } //// FIN: SUPPRIMER PRODUIT ////

    override fun onCleared() {
        super.onCleared()
        httpClient.close()
    }
}

