package com.example.miprimeraapplogin

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.miprimeraapplogin.ui.theme.MiPrimeraAppLoginTheme

val FondoCine = Color(0xFF0B0B0F)
val TarjetaOscura = Color(0xFF16161E)
val RojoCine = Color(0xFFE50914)
val DoradoEstrella = Color(0xFFFFC107)

data class Pelicula(
    val titulo: String,
    val genero: String,
    val puntuacion: String,
    val colorInicio: Color,
    val colorFin: Color
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MiPrimeraAppLoginTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = FondoCine
                ) {
                    AppPeliculas()
                }
            }
        }
    }
}

@Composable
fun AppPeliculas() {
    var estaLogueado by remember { mutableStateOf(false) }
    var usuarioActual by remember { mutableStateOf("") }

    if (estaLogueado) {
        CatalogoPeliculas(
            correo = usuarioActual,
            alCerrarSesion = {
                estaLogueado = false
                usuarioActual = ""
            }
        )
    } else {
        LoginCine(
            alIniciarSesion = { correoIngresado ->
                usuarioActual = correoIngresado
                estaLogueado = true
            }
        )
    }
}

@Composable
fun LoginCine(alIniciarSesion: (String) -> Unit) {
    var correo by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var mensajeError by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF2B0508), FondoCine, FondoCine)
                )
            )
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(TarjetaOscura.copy(alpha = 0.92f))
                .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(20.dp))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "CINEFLIX",
                color = RojoCine,
                fontSize = 32.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 3.sp
            )
            Text(
                text = "Tu cartelera sin límites",
                color = Color.LightGray,
                fontSize = 13.sp
            )

            Spacer(modifier = Modifier.height(28.dp))

            OutlinedTextField(
                value = correo,
                onValueChange = { correo = it },
                label = { Text("Correo electrónico", color = Color.Gray) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = RojoCine,
                    unfocusedBorderColor = Color.DarkGray,
                    cursorColor = RojoCine
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Contraseña", color = Color.Gray) },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = RojoCine,
                    unfocusedBorderColor = Color.DarkGray,
                    cursorColor = RojoCine
                ),
                modifier = Modifier.fillMaxWidth()
            )

            if (mensajeError.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(text = mensajeError, color = Color(0xFFFF6B6B), fontSize = 13.sp)
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    if (correo.isBlank() || password.isBlank()) {
                        mensajeError = "Completa tu correo y contraseña"
                    } else if (correo == "admin@correo.com" && password == "1234") {
                        mensajeError = ""
                        alIniciarSesion(correo)
                    } else {
                        mensajeError = "Credenciales incorrectas"
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = RojoCine),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(
                    text = "INICIAR SESIÓN",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Acceso demo: admin@correo.com / 1234",
                color = Color.Gray,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
fun CatalogoPeliculas(correo: String, alCerrarSesion: () -> Unit) {
    val tendencias = listOf(
        Pelicula("Tron: Legado", "Ciencia Ficción", "9.1", Color(0xFF0052D4), Color(0xFF090D16)),
        Pelicula("Kimetsu: Tren Infinito", "Anime • Acción", "9.5", Color(0xFFB31217), Color(0xFF14090A)),
        Pelicula("Duna: Parte Dos", "Aventura", "9.3", Color(0xFFC7791A), Color(0xFF1A1208)),
        Pelicula("Interestelar", "Espacio", "9.6", Color(0xFF283E51), Color(0xFF0A0F14)),
        Pelicula("Spider-Verse", "Animación", "9.4", Color(0xFF8E2DE2), Color(0xFF140824))
    )

    val accion = listOf(
        Pelicula("John Wick 4", "Acción", "8.9", Color(0xFF4A00E0), Color(0xFF0F081C)),
        Pelicula("Batman", "Suspenso", "8.8", Color(0xFF8B0000), Color(0xFF0D0D0D)),
        Pelicula("Mad Max", "Acción", "9.0", Color(0xFFD35400), Color(0xFF170D06)),
        Pelicula("Misión Imposible", "Espías", "8.7", Color(0xFF1E3C72), Color(0xFF0A111F))
    )

    val terror = listOf(
        Pelicula("El Conjuro", "Terror", "8.4", Color(0xFF2C3E50), Color(0xFF080A0D)),
        Pelicula("Un Lugar en Silencio", "Suspenso", "8.6", Color(0xFF5A1818), Color(0xFF0D0606)),
        Pelicula("IT: Capítulo 1", "Terror", "8.5", Color(0xFF900C3F), Color(0xFF12040A)),
        Pelicula("Hereditary", "Terror", "8.3", Color(0xFF3D3D3D), Color(0xFF0B0B0B))
    )

    var peliculaSeleccionada by remember { mutableStateOf("Tron: Legado") }

    Scaffold(
        containerColor = FondoCine,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "CINEFLIX",
                        color = RojoCine,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 2.sp
                    )
                    Text(
                        text = "Hola, $correo",
                        color = Color.Gray,
                        fontSize = 11.sp
                    )
                }

                TextButton(onClick = alCerrarSesion) {
                    Text(
                        text = "Salir",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item {
                BannerDestacado(tituloActivo = peliculaSeleccionada)
            }

            item {
                SeccionCarrusel(
                    tituloSeccion = "Tendencias ahora",
                    peliculas = tendencias,
                    alTocarPelicula = { peliculaSeleccionada = it.titulo }
                )
            }

            item {
                SeccionCarrusel(
                    tituloSeccion = "Acción y adrenalina",
                    peliculas = accion,
                    alTocarPelicula = { peliculaSeleccionada = it.titulo }
                )
            }

            item {
                SeccionCarrusel(
                    tituloSeccion = "Terror nocturno",
                    peliculas = terror,
                    alTocarPelicula = { peliculaSeleccionada = it.titulo }
                )
            }
        }
    }
}

@Composable
fun BannerDestacado(tituloActivo: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .height(210.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF9E0B14), Color(0xFF1F1124), Color(0xFF0E0E14))
                )
            )
            .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(18.dp))
            .padding(20.dp)
    ) {
        Column(
            modifier = Modifier.align(Alignment.BottomStart)
        ) {
            Surface(
                color = RojoCine,
                shape = RoundedCornerShape(6.dp)
            ) {
                Text(
                    text = "DESTACADA",
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = tituloActivo,
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Text(
                text = "Toca cualquier póster abajo para seleccionarlo",
                color = Color.LightGray,
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = { },
                colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "▶  Reproducir",
                    color = Color.Black,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
fun SeccionCarrusel(
    tituloSeccion: String,
    peliculas: List<Pelicula>,
    alTocarPelicula: (Pelicula) -> Unit
) {
    Column(modifier = Modifier.padding(top = 18.dp)) {
        Text(
            text = tituloSeccion,
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(peliculas) { pelicula ->
                PosterVertical(
                    pelicula = pelicula,
                    alHacerClic = { alTocarPelicula(pelicula) }
                )
            }
        }
    }
}

@Composable
fun PosterVertical(pelicula: Pelicula, alHacerClic: () -> Unit) {
    Box(
        modifier = Modifier
            .width(130.dp)
            .height(195.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(pelicula.colorInicio, pelicula.colorFin)
                )
            )
            .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(14.dp))
            .clickable { alHacerClic() }
            .padding(10.dp)
    ) {
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.Black.copy(alpha = 0.6f))
                .padding(horizontal = 6.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "★ ${pelicula.puntuacion}",
                color = DoradoEstrella,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .size(44.dp)
                .clip(RoundedCornerShape(50))
                .background(Color.White.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "▶",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Column(modifier = Modifier.align(Alignment.BottomStart)) {
            Text(
                text = pelicula.titulo,
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = pelicula.genero,
                color = Color.LightGray,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewAppPeliculas() {
    MiPrimeraAppLoginTheme {
        CatalogoPeliculas(correo = "admin@correo.com", alCerrarSesion = {})
    }
}