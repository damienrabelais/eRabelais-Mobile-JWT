package com.sio22.erabelais.ecrans

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import com.sio22.erabelais.viewmodel.ProduitViewModel // Ajustez l'import de votre ViewModel si besoin
import androidx.compose.runtime.*
import coil.compose.AsyncImage

@Composable
fun EcranDetailProduit(
    produitId: String, // Récupéré de la navigation pour identifier le produit
    viewModel: ProduitViewModel, // Le ViewModel pour effectuer l'appel API
    onNaviguerVersModifier: (String) -> Unit, // <-- Le callback de navigation
    retourListe: () -> Unit
) {
    // Déclaration état boîte de dialogue (pour suppression)
    var openDialog by remember { mutableStateOf(false) }

    // Déclenche chargement du produit par son ID dès que l'écran apparaît
    LaunchedEffect(produitId) {
        viewModel.chargerProduitDetail(produitId)
    }

    // Observe les états du ViewModel
    val produit by viewModel.produitDetail.collectAsState()
    val isLoading by viewModel.isLoadingDetail.collectAsState()
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Détail du produit", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))
        when {
            isLoading -> {
                // Indicateur de chargement respectant l'espace visuel
                CircularProgressIndicator()
            }
            produit != null -> {
                Text(text = "Référence : ${produit!!.reference}", style = MaterialTheme.typography.bodyLarge)
                Text(text = "Libellé : ${produit!!.libelle}", style = MaterialTheme.typography.bodyLarge)
                Text(text = "Prix HT : ${produit!!.prixHt} €", style = MaterialTheme.typography.bodyLarge)
                Text(text = "En stock : ${produit!!.quantiteEnStock}", style = MaterialTheme.typography.bodyLarge)
                if (produit!!.image != null) {
                    AsyncImage(
                        model = "http://10.0.2.2:8080/assets/images/${produit!!.image}",
                        contentDescription = "Image du produit ${produit!!.libelle}",
                        modifier = Modifier
                            .size(150.dp)
                            .padding(vertical = 8.dp)
                    )
                } else {
                    Text(text = "Image : Aucune", style = MaterialTheme.typography.bodyLarge)
                }
            }
            else -> {
                Text(text = "Aucun produit trouvé ou erreur de chargement.")
            }
        }
        Spacer(modifier = Modifier.height(24.dp))

        ///// Modifier un produit /////
        Button(onClick = {
            onNaviguerVersModifier(produitId) // On appelle le callback avec l'ID
        }) {
            Text(text = "Modifier ce produit")
        } ///// FIN : Modifier un produit /////

        ///// Supprimer un produit (avec boite confirmation /////
        Button(
            onClick = { openDialog = true }, // On ouvre la boîte de dialogue
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
        ) {
            Text(text = "Supprimer ce produit", color = MaterialTheme.colorScheme.onError)
        }
        // La boîte de dialogue (AlertDialog)
        if (openDialog) {
            AlertDialog(
                onDismissRequest = { openDialog = false },
                title = { Text(text = "Confirmation de suppression") },
                text = { Text(text = "Êtes-vous sûr de vouloir supprimer définitivement ce produit ?") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            openDialog = false
                            // Appel au ViewModel pour supprimer sur le serveur, puis retour à la liste
                            viewModel.supprimerProduit(
                                id = produitId,
                                onSuccess = { retourListe() }
                            )
                        }
                    ) {
                        Text("Supprimer", color = MaterialTheme.colorScheme.error)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { openDialog = false }) {
                        Text("Annuler")
                    }
                }
            )
        }
        // Bouton Retour liste
        Button(onClick = retourListe) {
            Text(text = "Retour à la liste")
        }
    }
}

