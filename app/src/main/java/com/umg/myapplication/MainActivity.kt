package com.umg.myapplication

import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.umg.myapplication.ui.theme.MyApplicationTheme
import java.io.OutputStreamWriter
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MyApplicationTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    PantallaRegistro()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaRegistro() {
    val context = LocalContext.current
    val opciones = stringArrayResource(id = R.array.tipos_combustible)
    var tipoSeleccionado by remember { mutableStateOf(opciones[0]) }
    var precio by remember { mutableStateOf("") }
    var expandido by remember { mutableStateOf(false) }
    var listaPrecios by remember { mutableStateOf<List<String>>(emptyList()) }

    LaunchedEffect(Unit) {
        listaPrecios = leerPrecios(context)
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(text = "Combustible GT", style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(16.dp))

        ExposedDropdownMenuBox(
            expanded = expandido,
            onExpandedChange = { expandido = !expandido }
        ) {
            OutlinedTextField(
                value = tipoSeleccionado,
                onValueChange = {},
                readOnly = true,
                label = { Text("Tipo") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandido) },
                modifier = Modifier.menuAnchor().fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = expandido,
                onDismissRequest = { expandido = false }
            ) {
                opciones.forEach { opcion ->
                    DropdownMenuItem(
                        text = { Text(opcion) },
                        onClick = {
                            tipoSeleccionado = opcion
                            expandido = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = precio,
            onValueChange = { precio = it },
            label = { Text("Precio (Q)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                if (precio.isNotBlank()) {
                    guardarDato(context, tipoSeleccionado, precio)
                    listaPrecios = leerPrecios(context)
                    precio = ""
                    Toast.makeText(context, "Registrado", Toast.LENGTH_SHORT).show()
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Guardar")
        }

        Spacer(modifier = Modifier.height(16.dp))
        HorizontalDivider()
        Spacer(modifier = Modifier.height(16.dp))

        Text(text = "Historial", style = MaterialTheme.typography.titleLarge)

        LazyColumn(modifier = Modifier.weight(1f)) {
            items(listaPrecios) { registro ->
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Text(text = registro, modifier = Modifier.padding(16.dp))
                }
            }
        }
    }
}

fun guardarDato(context: Context, tipo: String, precio: String) {
    try {
        val fecha = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
        val registro = "$tipo: Q$precio ($fecha)\n"
        val archivo = context.openFileOutput("precios.txt", Context.MODE_APPEND)
        val writer = OutputStreamWriter(archivo)
        writer.append(registro)
        writer.close()
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

fun leerPrecios(context: Context): List<String> {
    val lista = mutableListOf<String>()
    try {
        val fileInput = context.openFileInput("precios.txt")
        fileInput.bufferedReader().useLines { lines ->
            lines.forEach { if (it.isNotBlank()) lista.add(it) }
        }
    } catch (e: Exception) {
        return emptyList()
    }
    return lista.reversed()
}