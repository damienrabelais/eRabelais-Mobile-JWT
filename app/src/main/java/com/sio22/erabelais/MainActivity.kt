package com.sio22.erabelais

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.sio22.erabelais.ecrans.*
import com.sio22.erabelais.navigation.Destination

// Pour accéder à nos ViewModels
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sio22.erabelais.viewmodel.ProduitViewModel
import com.sio22.erabelais.viewmodel.AuthViewModel

class MainActivity : ComponentActivity() { // Début bloc de la classe MainActivity
    override fun onCreate(savedInstanceState: Bundle?) { // Début bloc de la méthode onCreate
        super.onCreate(savedInstanceState)

        setContent { // Début bloc de l'interface graphique (Compose)
            MaterialTheme { // Début bloc du thème général de l'application
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) { // Début bloc du conteneur principal (Surface)
                    val navController = rememberNavController()

                    // On instancie nos ViewModels avant le NavHost
                    val produitViewModel: ProduitViewModel = viewModel()
                    val authViewModel: AuthViewModel = viewModel()

                    NavHost(
                        navController = navController,
                        // Le point de départ change dynamiquement selon l'état de connexion
                        startDestination = if (authViewModel.estConnecte) Destination.Accueil.route else Destination.Login.route
                    ) { // Début bloc de configuration du graphe de navigation (routes)

                        // 0. Écran de Connexion (Sécurité)
                        composable(Destination.Login.route) {
                            EcranLogin(
                                messageErreur = authViewModel.messageErreur,
                                onValider = { identifiant, motDePasse ->
                                    authViewModel.authentifier(identifiant, motDePasse)
                                    // Si la connexion réussit, on navigue vers l'accueil et
                                    // on nettoie l'historique du login
                                    if (authViewModel.estConnecte) {
                                        navController.navigate(Destination.Accueil.route) {
                                            popUpTo(Destination.Login.route) { inclusive = true }
                                        }
                                    }
                                }
                            )
                        }

                        composable(Destination.Accueil.route) { // Début bloc route : Écran d'accueil
                            EcranAccueil(
                                versListe = { navController.navigate(Destination.Liste.route) },
                                versAjout = { navController.navigate(Destination.Ajout.route) },
                                surDeconnexion = {
                                    authViewModel.deconnecter() // Remet `estConnecte` à false
                                    navController.navigate(Destination.Login.route) { // retour login
                                        // ! Supprime l'historique NAVIGATION pour empêcher
                                        // de revenir en arrière avec le bouton physique du téléphone
                                        popUpTo(Destination.Accueil.route) { inclusive = true }
                                    }
                                }
                            )
                        } // Fin bloc route : Écran d'accueil

                        composable(Destination.Liste.route) { // Début bloc route : Écran de la liste
                            EcranListeProduits(
                                viewModel = produitViewModel, // On passe le ViewModel au lieu de la liste en dur
                                surClicProduit = { produit ->
                                    navController.navigate(Destination.Detail.creerRoute(produit.reference))
                                },
                                retourAccueil = { navController.popBackStack() }
                            )
                        } // Fin bloc route : Écran de la liste

                        // 2. Écran de détail
                        composable(Destination.Detail.route) { backStackEntry ->
                            val reference = backStackEntry.arguments?.getString("reference") ?: ""
                            EcranDetailProduit(
                                produitId = reference,
                                viewModel = produitViewModel,
                                onNaviguerVersModifier = { id ->
                                    navController.navigate(Destination.Modifier.creerRoute(id))
                                },
                                retourListe = { navController.popBackStack() }
                            )
                        } // FIN détail

                        composable(Destination.Ajout.route) { // Début bloc route : Écran d'ajout
                            EcranAjoutProduit(
                                viewModel = produitViewModel, // <-- Il faut passer le ViewModel ici !
                                retourAccueil = { navController.popBackStack() } // dépilement
                            )
                        } // Fin bloc route : Écran d'ajout


                        // Déclaration de la route de modification
                        composable(route = Destination.Modifier.route) { backStackEntry ->
                            // On récupère le paramètre "reference" passé dans l'URL (ex: "P77")
                            val produitId = backStackEntry.arguments?.getString("reference") ?: ""
                            // On affiche notre écran de modification en lui passant l'ID, le ViewModel et le retour arrière
                            EcranModifierProduit(
                                produitId = produitId,
                                viewModel = produitViewModel,
                                retourDetail = {
                                    // Action de retour (retour arrière via dépilement sur pile de navigation)
                                    navController.popBackStack()
                                }
                            )
                        }

                    } // Fin bloc du NavHost
                } // Fin bloc de la Surface
            } // Fin bloc du MaterialTheme
        } // Fin bloc setContent
    } // Fin bloc onCreate
} // Fin bloc MainActivity

