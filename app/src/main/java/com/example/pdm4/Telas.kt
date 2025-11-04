package com.example.pdm4

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TelaPrincipal() {
    var nomeCasa by remember { mutableStateOf("") }
    var enderecoCasa by remember { mutableStateOf("") }
    var doces by remember { mutableStateOf(listOf<Doce>()) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Cadastro de Casas de Doces") },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color(0xFF1A1A1A),
                    titleContentColor = Color.White
                )
            )
        },
        containerColor = Color(0xFF121212)
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize()
                .background(Color(0xFF121212))
        ) {
            Text(
                text = "Informações da Casa",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            // Campo: Nome da Casa
            OutlinedTextField(
                value = nomeCasa,
                onValueChange = { nomeCasa = it },
                label = { Text("Nome da Casa") },
                placeholder = { Text("Ex: Casa da Esquina") },
                modifier = Modifier.fillMaxWidth(),
                colors = TextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedContainerColor = Color(0xFF2A2A2A),
                    unfocusedContainerColor = Color(0xFF2A2A2A),
                    cursorColor = Color(0xFFFF6B35),
                    focusedIndicatorColor = Color(0xFFFF6B35),
                    unfocusedIndicatorColor = Color.Gray,
                    focusedLabelColor = Color(0xFFFF6B35)
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Campo: Endereço
            OutlinedTextField(
                value = enderecoCasa,
                onValueChange = { enderecoCasa = it },
                label = { Text("Endereço") },
                placeholder = { Text("Ex: Rua das Bruxas, 123") },
                modifier = Modifier.fillMaxWidth(),
                colors = TextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedContainerColor = Color(0xFF2A2A2A),
                    unfocusedContainerColor = Color(0xFF2A2A2A),
                    cursorColor = Color(0xFFFF6B35),
                    focusedIndicatorColor = Color(0xFFFF6B35),
                    unfocusedIndicatorColor = Color.Gray,
                    focusedLabelColor = Color(0xFFFF6B35)
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Doces Cadastrados",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            LazyColumn(modifier = Modifier.weight(1f)) {
                items(doces) { doce ->
                    CardDoceItem(doce = doce, aoExcluir = {
                        doces = doces - doce
                    })
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    if (nomeCasa.isNotBlank() && enderecoCasa.isNotBlank()) {
                        doces = doces + Doce("", "")
                        nomeCasa = ""
                        enderecoCasa = ""
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6B35)),
                modifier = Modifier.align(Alignment.End)
            ) {
                Text("Adicionar Doce")
            }
        }
    }
}

@Composable
fun CardDoceItem(doce: Doce, aoExcluir: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A))
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (doce.tipo.isBlank()) "Novo Doce" else doce.tipo,
                color = Color.White,
                fontWeight = FontWeight.SemiBold
            )
            TextButton(onClick = aoExcluir) {
                Text("Excluir", color = Color(0xFFFF6B35))
            }
        }
    }
}

@Composable
fun CardDoceInput(doce: Doce, aoDoceAlterado: (Doce) -> Unit) {
    OutlinedTextField(
        value = doce.tipo,
        onValueChange = { aoDoceAlterado(doce.copy(tipo = it)) },
        label = { Text("Tipo") },
        placeholder = { Text("Ex: Chocolate") },
        modifier = Modifier.fillMaxWidth(),
        colors = TextFieldDefaults.colors(
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedContainerColor = Color(0xFF1A1A1A),
            unfocusedContainerColor = Color(0xFF1A1A1A),
            cursorColor = Color(0xFFFF6B35),
            focusedIndicatorColor = Color(0xFFFF6B35),
            unfocusedIndicatorColor = Color.Gray,
            focusedLabelColor = Color(0xFFFF6B35)
        )
    )
}

data class Doce(
    val tipo: String,
    val sabor: String
)
