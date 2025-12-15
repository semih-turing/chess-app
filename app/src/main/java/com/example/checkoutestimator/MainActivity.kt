package com.example.checkoutestimator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    CheckoutEstimatorScreen()
                }
            }
        }
    }
}

@Composable
private fun CheckoutEstimatorScreen() {
    var totalAmountText by remember { mutableStateOf("") }
    var itemCountText by remember { mutableStateOf("") }

    val totalAmount = totalAmountText.toDoubleOrNull()
    val itemCount = itemCountText.toIntOrNull()

    // Divide-by-zero risk area, intentionally guarded
    val resultMessage = when {
        totalAmount == null -> "Enter a valid total amount."
        itemCount == null -> "Enter a valid item count."
        itemCount == 0 -> "Item count cannot be 0 (prevents divide-by-zero)."
        else -> {
            val estimatedUnitPrice = totalAmount / itemCount
            "Estimated unit price: %.2f".format(estimatedUnitPrice)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Checkout Estimator",
            style = MaterialTheme.typography.headlineSmall
        )

        OutlinedTextField(
            value = totalAmountText,
            onValueChange = { totalAmountText = it },
            label = { Text("Total amount") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = itemCountText,
            onValueChange = { itemCountText = it },
            label = { Text("Item count") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Card(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = resultMessage,
                modifier = Modifier.padding(16.dp),
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}
