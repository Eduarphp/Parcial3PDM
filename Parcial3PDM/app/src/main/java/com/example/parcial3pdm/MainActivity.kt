package com.example.parcial3pdm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import com.example.parcial3pdm.screens.HomeScreen
import com.example.parcial3pdm.screens.VoteMassiveScreen
import com.example.parcial3pdm.ui.theme.Parcial3PDMTheme


class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {

            Parcial3PDMTheme {


                var pantalla by remember {
                    mutableStateOf("home")
                }


                when(pantalla){


                    "home" -> {

                        HomeScreen(

                            onVoteMassiveClick = {

                                pantalla = "vote"

                            }

                        )

                    }


                    "vote" -> {

                        VoteMassiveScreen()

                    }


                }


            }

        }

    }

}