package com.pdm0126.sondeouca

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.room.Room
import com.pdm0126.sondeouca.data.database.SondeoDatabase
import com.pdm0126.sondeouca.data.repository.KtorEncuestaRepositoryImpl
import com.pdm0126.sondeouca.ui.screens.PantallaEncuesta
import com.pdm0126.sondeouca.ui.screens.PantallaInicio
import com.pdm0126.sondeouca.ui.screens.PantallaResultados
import com.pdm0126.sondeouca.ui.theme.SondeoUCATheme
import com.pdm0126.sondeouca.ui.viewmodel.EncuestaViewModel
import com.pdm0126.sondeouca.ui.viewmodel.EncuestaViewModelFactory

class MainActivity : ComponentActivity() {

    private lateinit var database: SondeoDatabase
    private lateinit var repository: KtorEncuestaRepositoryImpl

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        database = Room.databaseBuilder(
            applicationContext,
            SondeoDatabase::class.java, "sondeouca-database"
        ).build()

        repository = KtorEncuestaRepositoryImpl(
            database.preguntaDao(),
            database.opcionVotoDao()
        )

        val viewModel: EncuestaViewModel by viewModels {
            EncuestaViewModelFactory(repository)
        }

        enableEdgeToEdge()
        setContent {
            SondeoUCATheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()

                    NavHost(navController = navController, startDestination = "inicio") {
                        composable("inicio") {
                            PantallaInicio(
                                alIrAVotar = { claveApi ->
                                    navController.navigate("encuesta/$claveApi")
                                }
                            )
                        }
                        composable("encuesta/{claveApi}") { backStackEntry ->
                            val claveApi = backStackEntry.arguments?.getString("claveApi") ?: ""
                            PantallaEncuesta(
                                viewModel = viewModel,
                                claveApi = claveApi,
                                alIrAResultados = {
                                    navController.navigate("resultados/$claveApi") {
                                        popUpTo("inicio") { inclusive = false }
                                    }
                                }
                            )
                        }
                        composable("resultados/{claveApi}") { backStackEntry ->
                            val claveApi = backStackEntry.arguments?.getString("claveApi") ?: ""
                            PantallaResultados(
                                viewModel = viewModel,
                                claveApi = claveApi,
                                alVolver = {
                                    navController.popBackStack("inicio", inclusive = false)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
