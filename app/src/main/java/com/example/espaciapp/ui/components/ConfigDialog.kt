package com.example.espaciapp.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog

/**
 * Diálogo para configurar la IP del ESP32
 */
@Composable
fun ConfigDialog(
    currentIp: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var ipText by remember { mutableStateOf(currentIp) }
    var isError by remember { mutableStateOf(false) }
    
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Configurar ESP32",
                    style = MaterialTheme.typography.headlineSmall
                )
                
                Text(
                    text = "Ingresa la dirección IP del ESP32",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                OutlinedTextField(
                    value = ipText,
                    onValueChange = {
                        ipText = it
                        isError = !isValidIp(it)
                    },
                    label = { Text("IP del ESP32") },
                    placeholder = { Text("192.168.1.100") },
                    isError = isError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                
                if (isError) {
                    Text(
                        text = "Formato de IP inválido",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancelar")
                    }
                    
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    Button(
                        onClick = {
                            if (!isError && ipText.isNotBlank()) {
                                onConfirm(ipText)
                            }
                        },
                        enabled = !isError && ipText.isNotBlank()
                    ) {
                        Text("Guardar")
                    }
                }
            }
        }
    }
}

/**
 * Valida el formato de una dirección IP
 */
private fun isValidIp(ip: String): Boolean {
    if (ip.isBlank()) return true // Permitir vacío mientras escribe
    
    val parts = ip.split(".")
    if (parts.size != 4) return false
    
    return parts.all { part ->
        part.toIntOrNull()?.let { it in 0..255 } ?: false
    }
}
