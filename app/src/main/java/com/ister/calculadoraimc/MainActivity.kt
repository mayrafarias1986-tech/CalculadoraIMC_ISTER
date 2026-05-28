package com.ister.calculadoraimc

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ister.calculadoraimc.ui.theme.CalculadoraIMCTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CalculadoraIMCTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    NavigationApp()
                }
            }
        }
    }
}

// 3. NAVEGACIÓN Y CONFIGURACIÓN DE RUTAS
@Composable
fun NavigationApp() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "formulario") {
        composable("formulario") {
            FormularioScreen(onCalcularClick = { nombre, imc ->
                // [RETO 2] Múltiples Parámetros enviados en la ruta exacta
                navController.navigate("resultado/$nombre/$imc")
            })
        }
        composable(
            route = "resultado/{nombre}/{imc}",
            arguments = listOf(
                navArgument("nombre") { type = NavType.StringType },
                navArgument("imc") { type = NavType.FloatType }
            )
        ) { backStackEntry ->
            val nombre = backStackEntry.arguments?.getString("nombre") ?: "Usuario"
            val imc = backStackEntry.arguments?.getFloat("imc") ?: 0f

            ResultadoScreen(nombre = nombre, imc = imc, onVolverClick = {
                navController.popBackStack()
            })
        }
    }
}

// 2. PANTALLA 1: INGRESO DE DATOS, ESTADOS Y VALIDACIÓN
@Composable
fun FormularioScreen(onCalcularClick: (String, Float) -> Unit) {
    // Tres TextField con sus respectivos estados de control
    var nombre by remember { mutableStateOf("") }
    var pesoStr by remember { mutableStateOf("") }
    var alturaStr by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }

    // Requisito 1: Organización limpia con Column y Modifiers
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Requisito 1: Uso de Row para estructurar elementos de forma horizontal
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 32.dp)
        ) {
            Text(text = "📊 ", fontSize = 30.sp)
            Text(
                text = "Calculadora IMC",
                fontSize = 28.sp,
                style = MaterialTheme.typography.headlineLarge
            )
        }

        // Campo 1: Nombre del usuario
        OutlinedTextField(
            value = nombre,
            onValueChange = { nombre = it },
            label = { Text("Nombre del usuario") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp)) // Uso de Spacer para márgenes

        // Campo 2: Peso (en kilogramos)
        OutlinedTextField(
            value = pesoStr,
            onValueChange = { pesoStr = it },
            label = { Text("Peso (kg)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))

        // Campo 3: Altura (en metros)
        OutlinedTextField(
            value = alturaStr,
            onValueChange = { alturaStr = it },
            label = { Text("Altura (metros)") },
            placeholder = { Text("Ej: 1.75") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(24.dp))

        // [RETO 1] Mensaje de validación de color rojo si los datos son incorrectos o vacíos
        if (showError) {
            Text(
                text = "Por favor, ingresa valores válidos",
                color = Color.Red,
                fontSize = 16.sp,
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }

        Button(
            onClick = {
                val peso = pesoStr.toFloatOrNull()
                val altura = alturaStr.toFloatOrNull()

                // Condición: No vacíos, numéricos y mayores a cero
                if (nombre.isBlank() || peso == null || altura == null || peso <= 0 || altura <= 0) {
                    showError = true
                } else {
                    showError = false
                    val imcCalculado = peso / (altura * altura) // Fórmula requerida

                    // Respaldamos los datos para enviarlos y vaciamos los campos para cuando regrese
                    val nombreEnvio = nombre
                    nombre = ""
                    pesoStr = ""
                    alturaStr = ""

                    onCalcularClick(nombreEnvio, imcCalculado)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(55.dp)
        ) {
            Text(text = "Calcular", fontSize = 18.sp)
        }
    }
}

// 3. PANTALLA 2: RECEPCIÓN, CLASIFICACIÓN Y RETOS VISUALES
@Composable
fun ResultadoScreen(nombre: String, imc: Float, onVolverClick: () -> Unit) {
    val categoria: String
    val colorCategoria: Color

    // Estructura when para clasificar rangos de IMC y asignar colores dinámicos [RETO 3]
    when {
        imc < 18.5f -> {
            categoria = "Bajo peso"
            colorCategoria = Color.Red
        }
        imc in 18.5f..24.9f -> {
            categoria = "Peso normal"
            colorCategoria = Color(0xFF4CAF50) // Verde ordenado
        }
        imc in 25.0f..29.9f -> {
            categoria = "Sobrepeso"
            colorCategoria = Color(0xFFFF9800) // Naranja
        }
        else -> {
            categoria = "Obesidad"
            colorCategoria = Color.Red
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Saludo personalizado usando el parámetro recibido
        Text(
            text = "Hola $nombre, tu resultado es:",
            fontSize = 22.sp,
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(16.dp))

        // Muestra del IMC formateado a un decimal
        Text(
            text = "%.1f".format(imc),
            fontSize = 72.sp,
            style = MaterialTheme.typography.displayLarge
        )
        Spacer(modifier = Modifier.height(16.dp))

        // Texto de categoría con cambio de color en tiempo de ejecución
        Text(
            text = categoria,
            fontSize = 32.sp,
            color = colorCategoria,
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(modifier = Modifier.height(48.dp))

        // Botón de retorno que limpia la pila
        Button(
            onClick = onVolverClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(55.dp)
        ) {
            Text(text = "Volver", fontSize = 18.sp)
        }
    }
}