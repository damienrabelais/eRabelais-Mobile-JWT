package com.sio22.erabelais.ecrans

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sio22.erabelais.viewmodel.ProduitViewModel
@Composable
// fun EcranAjoutProduit(retourAccueil: () -> Unit)
fun EcranAjoutProduit(
    viewModel: ProduitViewModel, // <-- Ajout du ViewModel pour communiquer avec l'API
    retourAccueil: () -> Unit
)
{
    var referenceSaisie by remember { mutableStateOf("") }
    var libelleSaisi by remember { mutableStateOf("") }
    var prixSaisi by remember { mutableStateOf("") }
    var stockSaisi by remember { mutableStateOf("") }
    var nomImage by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Ajouter un nouveau produit", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = referenceSaisie,
            onValueChange = { referenceSaisie = it },
            label = { Text("Référence (ex: P20)") }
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
        // AJOUT d'un champ de saisie pour le nom de l'image
        OutlinedTextField(
            value = nomImage,
            onValueChange = { nomImage = it },
            label = { Text("Nom Image") }
        )
        Spacer(modifier = Modifier.height(24.dp))

        Button(onClick = {
            // Appel de la méthode du ViewModel pour envoyer les données au serveur
            viewModel.ajouterProduit(
                reference = referenceSaisie,
                libelle = libelleSaisi,
                prixHt = prixSaisi.toDoubleOrNull() ?: 0.0, // Sécurisation de la conversion
                quantiteEnStock = stockSaisi.toIntOrNull() ?: 0,
                image = nomImage, // champ obligatoirement renseigné, type String (pas String?)
            )
            // Retour à l'écran précédent
            retourAccueil()
        }) {
            Text(text = "Enregistrer et retour")
        }

    }
}