package com.example.miprimeraapplogin

import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.miprimeraapplogin.ui.theme.MiPrimeraAppLoginTheme

val FondoCine = Color(0xFF0B0B0F)
val TarjetaOscura = Color(0xFF16161E)
val RojoCine = Color(0xFFE50914)
val DoradoEstrella = Color(0xFFFFC107)

data class Usuario(
    val nombre: String,
    val correo: String,
    val password: String,
    val fotoUri: Uri? = null
)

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
    // Lista de usuarios registrados en memoria (incluye uno de prueba por defecto)
    val usuariosRegistrados = remember {
        mutableStateListOf(
            Usuario(
                nombre = "Admin Cine",
                correo = "admin@correo.com",
                password = "1234",
                fotoUri = null
            )
        )
    }

    var usuarioLogueado by remember { mutableStateOf<Usuario?>(null) }

    // Animación suave entre la pantalla de Acceso y el Catálogo
    AnimatedContent(
        targetState = usuarioLogueado,
        transitionSpec = {
            (fadeIn(animationSpec = tween(450)) + slideInHorizontally { it / 4 }) togetherWith
                    (fadeOut(animationSpec = tween(300)) + slideOutHorizontally { -it / 4 })
        },
        label = "transicion_pantalla_principal"
    ) { usuarioActual ->
        if (usuarioActual != null) {
            CatalogoPeliculas(
                usuario = usuarioActual,
                alActualizarFoto = { nuevaUri ->
                    val actualizado = usuarioActual.copy(fotoUri = nuevaUri)
                    usuarioLogueado = actualizado
                    val index = usuariosRegistrados.indexOfFirst { it.correo == actualizado.correo }
                    if (index != -1) usuariosRegistrados[index] = actualizado
                },
                alCerrarSesion = {
                    usuarioLogueado = null
                }
            )
        } else {
            PantallaAuth(
                usuarios = usuariosRegistrados,
                alRegistrarUsuario = { nuevoUsuario ->
                    usuariosRegistrados.add(nuevoUsuario)
                    usuarioLogueado = nuevoUsuario
                },
                alIniciarSesion = { usuarioEncontrado ->
                    usuarioLogueado = usuarioEncontrado
                }
            )
        }
    }
}

@Composable
fun PantallaAuth(
    usuarios: List<Usuario>,
    alRegistrarUsuario: (Usuario) -> Unit,
    alIniciarSesion: (Usuario) -> Unit
) {
    var esRegistro by remember { mutableStateOf(false) }
    var nombre by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var fotoUri by remember { mutableStateOf<Uri?>(null) }
    var mensajeError by remember { mutableStateOf("") }

    // Selector nativo de fotos de Android (no requiere permisos extra)
    val selectorFoto = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uriSeleccionada ->
        if (uriSeleccionada != null) {
            fotoUri = uriSeleccionada
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF2B0508), FondoCine, FondoCine)
                )
            )
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(TarjetaOscura.copy(alpha = 0.94f))
                .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(22.dp))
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

            AnimatedContent(
                targetState = esRegistro,
                transitionSpec = { fadeIn(tween(250)) togetherWith fadeOut(tween(200)) },
                label = "subtitulo_auth"
            ) { modoRegistro ->
                Text(
                    text = if (modoRegistro) "Crea tu perfil cinematográfico" else "Tu cartelera sin límites",
                    color = Color.LightGray,
                    fontSize = 13.sp
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Sección animada para Registro (Foto opcional + Nombre)
            AnimatedVisibility(visible = esRegistro) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(86.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF242430))
                            .border(2.dp, RojoCine, CircleShape)
                            .clickable {
                                selectorFoto.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (fotoUri != null) {
                            AvatarUsuario(
                                fotoUri = fotoUri,
                                nombre = nombre.ifBlank { "U" },
                                tamano = 86.dp
                            )
                        } else {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(text = "+", color = RojoCine, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                                Text(text = "Foto", color = Color.LightGray, fontSize = 11.sp)
                            }
                        }
                    }

                    Text(
                        text = if (fotoUri == null) "Toca para añadir foto (opcional)" else "Toca para cambiar foto",
                        color = Color.Gray,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(top = 6.dp, bottom = 14.dp)
                    )

                    OutlinedTextField(
                        value = nombre,
                        onValueChange = { nombre = it },
                        label = { Text("Tu nombre", color = Color.Gray) },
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
                }
            }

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

            AnimatedVisibility(visible = mensajeError.isNotEmpty()) {
                Text(
                    text = mensajeError,
                    color = Color(0xFFFF6B6B),
                    fontSize = 13.sp,
                    modifier = Modifier.padding(top = 10.dp)
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            Button(
                onClick = {
                    val correoLimpio = correo.trim()
                    if (esRegistro) {
                        when {
                            nombre.isBlank() || correoLimpio.isBlank() || password.isBlank() -> {
                                mensajeError = "Completa nombre, correo y contraseña"
                            }
                            usuarios.any { it.correo.equals(correoLimpio, ignoreCase = true) } -> {
                                mensajeError = "Ese correo ya está registrado"
                            }
                            else -> {
                                mensajeError = ""
                                alRegistrarUsuario(
                                    Usuario(
                                        nombre = nombre.trim(),
                                        correo = correoLimpio,
                                        password = password,
                                        fotoUri = fotoUri
                                    )
                                )
                            }
                        }
                    } else {
                        val encontrado = usuarios.find {
                            it.correo.equals(correoLimpio, ignoreCase = true) && it.password == password
                        }
                        if (correoLimpio.isBlank() || password.isBlank()) {
                            mensajeError = "Ingresa tu correo y contraseña"
                        } else if (encontrado != null) {
                            mensajeError = ""
                            alIniciarSesion(encontrado)
                        } else {
                            mensajeError = "Correo o contraseña incorrectos"
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = RojoCine),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(
                    text = if (esRegistro) "CREAR CUENTA" else "INICIAR SESIÓN",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            TextButton(
                onClick = {
                    esRegistro = !esRegistro
                    mensajeError = ""
                }
            ) {
                Text(
                    text = if (esRegistro) "¿Ya tienes cuenta? Inicia sesión" else "¿No tienes cuenta? Regístrate aquí",
                    color = Color.LightGray,
                    fontSize = 13.sp
                )
            }

            if (!esRegistro) {
                Text(
                    text = "Demo rápida: admin@correo.com / 1234",
                    color = Color.Gray,
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
fun AvatarUsuario(fotoUri: Uri?, nombre: String, tamano: Dp, alHacerClic: (() -> Unit)? = null) {
    val context = LocalContext.current

    // Convierte el Uri de la galería en Bitmap nativo de Android
    val bitmap = remember(fotoUri) {
        if (fotoUri == null) null
        else {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    val source = ImageDecoder.createSource(context.contentResolver, fotoUri)
                    ImageDecoder.decodeBitmap(source)
                } else {
                    @Suppress("DEPRECATION")
                    MediaStore.Images.Media.getBitmap(context.contentResolver, fotoUri)
                }
            } catch (e: Exception) {
                null
            }
        }
    }

    Box(
        modifier = Modifier
            .size(tamano)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(listOf(RojoCine, Color(0xFF7A060C)))
            )
            .border(1.5.dp, Color.White.copy(alpha = 0.35f), CircleShape)
            .then(if (alHacerClic != null) Modifier.clickable { alHacerClic() } else Modifier),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "Foto de perfil",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                text = nombre.firstOrNull()?.uppercase() ?: "U",
                color = Color.White,
                fontSize = (tamano.value * 0.42f).sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun CatalogoPeliculas(
    usuario: Usuario,
    alActualizarFoto: (Uri) -> Unit,
    alCerrarSesion: () -> Unit
) {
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

    // También permite cambiar la foto tocando el avatar dentro del catálogo
    val cambiarFotoCatalogo = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { nuevaUri ->
        if (nuevaUri != null) {
            alActualizarFoto(nuevaUri)
        }
    }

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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AvatarUsuario(
                        fotoUri = usuario.fotoUri,
                        nombre = usuario.nombre,
                        tamano = 42.dp,
                        alHacerClic = {
                            cambiarFotoCatalogo.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Hola, ${usuario.nombre}",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Toca tu foto para cambiarla",
                            color = Color.Gray,
                            fontSize = 11.sp
                        )
                    }
                }

                TextButton(onClick = alCerrarSesion) {
                    Text(
                        text = "Salir",
                        color = RojoCine,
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
        Column(modifier = Modifier.align(Alignment.BottomStart)) {
            Surface(color = RojoCine, shape = RoundedCornerShape(6.dp)) {
                Text(
                    text = "DESTACADA",
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Animación al cambiar el título de la película seleccionada
            AnimatedContent(
                targetState = tituloActivo,
                transitionSpec = { fadeIn(tween(250)) togetherWith fadeOut(tween(200)) },
                label = "titulo_banner"
            ) { titulo ->
                Text(
                    text = titulo,
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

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
    // Animación de rebote suave al presionar el póster
    val interactionSource = remember { MutableInteractionSource() }
    val presionado by interactionSource.collectIsPressedAsState()
    val escala by animateFloatAsState(
        targetValue = if (presionado) 0.93f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "escala_poster"
    )

    Box(
        modifier = Modifier
            .scale(escala)
            .width(130.dp)
            .height(195.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(pelicula.colorInicio, pelicula.colorFin)
                )
            )
            .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(14.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) { alHacerClic() }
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
        CatalogoPeliculas(
            usuario = Usuario("Fernando", "admin@correo.com", "1234"),
            alActualizarFoto = {},
            alCerrarSesion = {}
        )
    }
}