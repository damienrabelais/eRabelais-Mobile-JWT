package com.sio22.erabelais.ecrans

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sio22.erabelais.modele.Produit
import com.sio22.erabelais.viewmodel.ProduitViewModel

@Composable
fun EcranListeProduits(
    viewModel: ProduitViewModel, // On passe le ViewModel en paramètre
    surClicProduit: (Produit) -> Unit,
    retourAccueil: () -> Unit
) {
    // Exécuté à l'affichage de l'écran (et lors d'une rotation d'écran)
    LaunchedEffect(Unit) {
        viewModel.chargerProduits()
    }
    // Observation de l'état depuis le ViewModel
    val produits by viewModel.produits.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Button(onClick = retourAccueil) {
            Text(text = "Retour à l'accueil")
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = "Liste des produits (API REST)", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(8.dp))

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(produits) { produit ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        onClick = { surClicProduit(produit) }
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(text = produit.libelle, style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "Prix HT : ${produit.prixHt} € | Stock : ${produit.quantiteEnStock}")
                        }
                    }
                }
            }
        }
    }
}