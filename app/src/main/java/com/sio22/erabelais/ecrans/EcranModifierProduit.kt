package com.sio22.erabelais.ecrans

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sio22.erabelais.viewmodel.ProduitViewModel

@Composable
fun EcranModifierProduit(
    produitId: String, // Pour savoir quel produit on modifie
    viewModel: ProduitViewModel,
    retourDetail: () -> Unit
) {
    // On observe le détail du produit depuis le ViewModel
    // produitDetail récupéré via variab. d'état maintenue par framework
    // produit : forcément renseigné, passage par écran détails
    val produit by viewModel.produitDetail.collectAsState()

    // Initialisation des variables d'état avec les valeurs du produit (si disponible, sinon vide)
    var referenceSaisie by remember(produit) { mutableStateOf(produit?.reference ?: "") }
    var libelleSaisi by remember(produit) { mutableStateOf(produit?.libelle ?: "") }
    var prixSaisi by remember(produit) { mutableStateOf(produit?.prixHt?.toString() ?: "") }
    // .toString() obligatoire car OutlinedTextField n'accepte que du String pour affichage
    var stockSaisi by remember(produit) { mutableStateOf(produit?.quantiteEnStock?.toString() ?: "") }
    var nomImage by remember(produit) { mutableStateOf(produit?.image ?: "") }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Modifier le produit", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = referenceSaisie,
            onValueChange = { referenceSaisie = it },
            label = { Text("Référence") }
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = libelleSaisi,
            onValueChange = { libelleSaisi = it },
            label = { Text("Libellé") }
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = prixSaisi,
            onValueChange = { prixSaisi = it },
            label = { Text("Prix HT") }
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = stockSaisi,
            onValueChange = { stockSaisi = it },
            label = { Text("Quantité en stock") }
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = nomImage,
            onValueChange = { nomImage = it },
            label = { Text("Nom Image") }
        )
        Spacer(modifier = Modifier.height(24.dp))

        // Bouton pour enregistrer les modifications
        Button(onClick = {
            viewModel.modifierProduit(
                id = produitId,
                reference = referenceSaisie,
                libelle = libelleSaisi,
                prixHt = prixSaisi.toDoubleOrNull() ?: 0.0,
                quantiteEnStock = stockSaisi.toIntOrNull() ?: 0,
                image = nomImage,
                onSuccess = {
                    // retour en écran précédent (on dépile)
                    retourDetail()
                    // retourDetail = { navController.popBackStack() } (voir appel : MainActivity)
                }
            )
        }) {
            Text(text = "Enregistrer les modifications")
        }
    }
}