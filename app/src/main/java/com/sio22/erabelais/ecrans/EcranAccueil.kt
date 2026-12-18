package com.sio22.erabelais.ecrans

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun EcranAccueil(
    versListe: () -> Unit,
    versAjout: () -> Unit,
    surDeconnexion: () -> Unit // <-- 1. Ajout indispensable du paramètre lambda
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Bienvenue dans eRabelais", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(24.dp))
        Button(onClick = versListe, modifier = Modifier.fillMaxWidth()) {
            Text(text = "Voir la liste des produits")
        }
        Spacer(modifier = Modifier.height(12.dp))
        Button(onClick = versAjout, modifier = Modifier.fillMaxWidth()) {
            Text(text = "Ajouter un produit")
        }

        // --- 2. Modifications indispensables pour le bouton de déconnexion ---
        Spacer(modifier = Modifier.height(24.dp))
        OutlinedButton(
            onClick = surDeconnexion,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
        ) {
            Text(text = "Se déconnecter")
        }
    }
}

