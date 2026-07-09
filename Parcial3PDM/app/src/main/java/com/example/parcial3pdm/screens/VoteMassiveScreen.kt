package com.example.parcial3pdm.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp


data class QuestionUI(
    val id: Int,
    val text: String,
    val options: List<OptionUI>
)

data class OptionUI(
    val id: Int,
    val value: String
)


@Composable
fun VoteMassiveScreen(){

    val questions = listOf(
        QuestionUI(
            id = 1,
            text = "¿Dónde almorzar?",
            options = listOf(
                OptionUI(10,"Comedor UCA"),
                OptionUI(11,"Pizzería La Esquina"),
                OptionUI(12,"Food trucks")
            )
        ),
        QuestionUI(
            id = 2,
            text = "¿Mejor sala de estudio?",
            options = listOf(
                OptionUI(20,"Biblioteca"),
                OptionUI(21,"Sala UCA")
            )
        )
    )


    val selected =
        remember {
            mutableStateMapOf<Int,Int>()
        }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ){

        Text(
            text = "Voto masivo",
            style = MaterialTheme.typography.headlineSmall
        )


        Spacer(
            modifier = Modifier.height(16.dp)
        )


        LazyColumn(
            modifier = Modifier.weight(1f)
        ){

            items(questions){ question ->


                Text(
                    text = question.text,
                    style = MaterialTheme.typography.titleMedium
                )


                question.options.forEach { option ->


                    Row(
                        modifier = Modifier.fillMaxWidth()
                    ){

                        RadioButton(
                            selected =
                                selected[question.id] == option.id,

                            onClick = {
                                selected[question.id] =
                                    option.id
                            }
                        )


                        Text(
                            text = option.value,
                            modifier = Modifier.padding(top=12.dp)
                        )
                    }

                }


                Spacer(
                    modifier = Modifier.height(20.dp)
                )

            }

        }


        Button(
            modifier = Modifier.fillMaxWidth(),

            onClick = {

                println(selected)

            }

        ){

            Text("Votar")

        }

    }

}