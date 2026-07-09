package com.example.parcial3pdm.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp


@Composable
fun HomeScreen(
    onVoteMassiveClick: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {

        Text(
            text = "RankeUCA",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(
            modifier = Modifier.height(30.dp)
        )


        Button(
            onClick = onVoteMassiveClick,
            modifier = Modifier.fillMaxWidth()
        ) {

            Text(
                text = "Voto masivo"
            )

        }

    }

}