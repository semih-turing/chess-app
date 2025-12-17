package com.example.checkoutestimator

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@Composable
fun FenScreen(navController: NavController, onFenLoaded: (String) -> Unit) {
    var fen by remember { mutableStateOf("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Enter FEN String")
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = fen,
            onValueChange = { fen = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("FEN") }
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = { onFenLoaded(fen) }) {
            Text("Load Game")
        }
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = { navController.popBackStack() }) {
            Text("Back")
        }
    }
}
