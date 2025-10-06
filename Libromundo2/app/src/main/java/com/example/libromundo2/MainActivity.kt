package com.example.libromundo2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.ClearAll
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Numbers
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.ShoppingBasket
import androidx.compose.material.icons.filled.Title
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.libromundo2.ui.theme.LibroMundoTheme

class MainActivity : ComponentActivity() {
    private val libroVista: LibroVista by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LibroMundoTheme {
                AplicacionLibreria(libroVista)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AplicacionLibreria(libroVista: LibroVista) {
    var mostrarDialogoResumen by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    // Estados de Snackbar del ViewModel
    LaunchedEffect(key1 = libroVista.mostrarSnackbarExito.value) {
        if (libroVista.mostrarSnackbarExito.value) {
            snackbarHostState.showSnackbar(libroVista.mensajeSnackbar.value)
            libroVista.ocultarSnackbarExito()
        }
    }

    LaunchedEffect(key1 = libroVista.mostrarSnackbarInfo.value) {
        if (libroVista.mostrarSnackbarInfo.value) {
            snackbarHostState.showSnackbar(libroVista.mensajeSnackbar.value)
            libroVista.ocultarSnackbarInfo()
        }
    }

    LaunchedEffect(key1 = libroVista.mostrarSnackbarAdvertencia.value) {
        if (libroVista.mostrarSnackbarAdvertencia.value) {
            snackbarHostState.showSnackbar(libroVista.mensajeSnackbar.value)
            libroVista.ocultarSnackbarAdvertencia()
        }
    }

    LaunchedEffect(key1 = libroVista.mostrarSnackbarDescuento.value) {
        if (libroVista.mostrarSnackbarDescuento.value) {
            snackbarHostState.showSnackbar(libroVista.mensajeSnackbar.value)
            libroVista.ocultarSnackbarDescuento()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            Icons.Default.MenuBook,
                            contentDescription = "Logo",
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            "LibroMundo",
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            )
        },
        floatingActionButton = {
            if (libroVista.mostrarResumenHabilitado.value) {
                FloatingActionButton(
                    onClick = { mostrarDialogoResumen = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    elevation = FloatingActionButtonDefaults.elevation(8.dp)
                ) {
                    Icon(Icons.Default.Receipt, "Resumen")
                }
            }
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Header con gradiente
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primary,
                                MaterialTheme.colorScheme.primaryContainer
                            )
                        )
                    )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        "Tu Librería Digital",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Agrega libros y obtén descuentos especiales",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
                    )
                }
            }

            // Contenido principal
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                // Tarjeta del formulario
                FormularioLibro(libroVista)

                Spacer(modifier = Modifier.height(16.dp))

                // Resumen rápido si hay cálculos
                if (libroVista.subtotal.value > 0) {
                    ResumenRapido(libroVista)
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // Lista de libros
                ListaLibros(libroVista)

                Spacer(modifier = Modifier.height(16.dp))

                // Botones de acción
                BotonesAccion(libroVista)

                Spacer(modifier = Modifier.height(32.dp))
            }
        }

        // Diálogos
        if (libroVista.mostrarDialogoError.value) {
            DialogoError(libroVista.mensajeError.value) { libroVista.ocultarError() }
        }

        if (mostrarDialogoResumen) {
            DialogoResumen(libroVista) { mostrarDialogoResumen = false }
        }

        if (libroVista.mostrarDialogoLimpieza.value) {
            DialogoLimpiezaCarrito(libroVista)
        }

        if (libroVista.mostrarDialogoEliminar.value && libroVista.libroAEliminar.value != null) {
            DialogoEliminarLibro(libroVista, libroVista.libroAEliminar.value!!)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormularioLibro(libroVista: LibroVista) {
    Card(
        modifier = Modifier
            .padding(16.dp)
            .shadow(8.dp, RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    Icons.Default.AddCircle,
                    contentDescription = "Agregar",
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    "Nuevo Libro",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            OutlinedTextField(
                value = libroVista.libroTitulo.value,
                onValueChange = { libroVista.actualizarTituloLibro(it) },
                label = { Text("Título del libro") },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = {
                    Icon(Icons.Default.Title, null, tint = MaterialTheme.colorScheme.primary)
                },
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = libroVista.libroPrecio.value,
                    onValueChange = { libroVista.actualizarPrecioLibro(it) },
                    label = { Text("Precio (S/.)") },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal
                    ),
                    leadingIcon = {
                        Icon(Icons.Default.AttachMoney, null, tint = MaterialTheme.colorScheme.primary)
                    },
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = libroVista.libroCantidad.value,
                    onValueChange = { libroVista.actualizarCantidadLibro(it) },
                    label = { Text("Cantidad") },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    ),
                    leadingIcon = {
                        Icon(Icons.Default.Numbers, null, tint = MaterialTheme.colorScheme.primary)
                    },
                    shape = RoundedCornerShape(12.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Selector de categoría
            var expandido by remember { mutableStateOf(false) }
            val categorias = listOf("Ficción", "No Ficción", "Ciencia", "Historia", "Infantil", "Tecnología")

            ExposedDropdownMenuBox(
                expanded = expandido,
                onExpandedChange = { expandido = !expandido }
            ) {
                OutlinedTextField(
                    value = libroVista.categoriaSeleccionada.value,
                    onValueChange = {},
                    label = { Text("Categoría") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                    readOnly = true,
                    leadingIcon = {
                        Icon(Icons.Default.Category, null, tint = MaterialTheme.colorScheme.primary)
                    },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandido) },
                    shape = RoundedCornerShape(12.dp)
                )

                ExposedDropdownMenu(
                    expanded = expandido,
                    onDismissRequest = { expandido = false }
                ) {
                    categorias.forEach { categoria ->
                        DropdownMenuItem(
                            text = { Text(categoria) },
                            onClick = {
                                libroVista.actualizarCategoriaSeleccionada(categoria)
                                expandido = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = { libroVista.agregarLibroAlCarrito() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp),
                elevation = ButtonDefaults.buttonElevation(4.dp)
            ) {
                Icon(Icons.Default.AddShoppingCart, "Agregar")
                Spacer(modifier = Modifier.width(8.dp))
                Text("AGREGAR AL CARRITO", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun ResumenRapido(libroVista: LibroVista) {
    Card(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    "Total parcial:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    "S/. ${"%.2f".format(libroVista.subtotal.value)}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            if (libroVista.porcentajeDescuento.value > 0) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.primary)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        "${libroVista.porcentajeDescuento.value}% OFF",
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun ListaLibros(libroVista: LibroVista) {
    Card(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    Icons.Default.ShoppingCart,
                    contentDescription = "Carrito",
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    "Mi Carrito (${libroVista.libros.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (libroVista.libros.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        Icons.Default.ShoppingBasket,
                        contentDescription = "Carrito vacío",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Tu carrito está vacío",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        "Agrega algunos libros para comenzar",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 400.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(libroVista.libros) { libro ->
                        ItemLibro(libro, libroVista)
                    }
                }
            }
        }
    }
}

@Composable
fun ItemLibro(libro: Libro, libroVista: LibroVista) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(2.dp, RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icono del libro
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Book,
                    contentDescription = "Libro",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Información del libro
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    libro.titulo,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Text(
                    libro.categoria,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "S/. ${"%.2f".format(libro.precio)}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        "× ${libro.cantidad}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            // Subtotal y botón eliminar
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "S/. ${"%.2f".format(libro.subtotal)}",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                IconButton(
                    onClick = { libroVista.solicitarEliminarLibro(libro) },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        Icons.Default.Delete,
                        "Eliminar",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
fun BotonesAccion(libroVista: LibroVista) {
    Row(
        modifier = Modifier.padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Button(
            onClick = { libroVista.calcularTotal() },
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(12.dp),
            elevation = ButtonDefaults.buttonElevation(4.dp),
            enabled = libroVista.libros.isNotEmpty()
        ) {
            Icon(Icons.Default.Calculate, "Calcular")
            Spacer(modifier = Modifier.width(8.dp))
            Text("CALCULAR TOTAL")
        }

        OutlinedButton(
            onClick = { libroVista.mostrarDialogoLimpieza.value = true },
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(12.dp),
            enabled = libroVista.libros.isNotEmpty()
        ) {
            Icon(Icons.Default.ClearAll, "Limpiar")
            Spacer(modifier = Modifier.width(8.dp))
            Text("LIMPIAR")
        }
    }
}

// Diálogos
@Composable
fun DialogoError(mensaje: String, alOcultar: () -> Unit) {
    AlertDialog(
        onDismissRequest = alOcultar,
        title = {
            Text("Error", color = MaterialTheme.colorScheme.error)
        },
        text = { Text(mensaje) },
        confirmButton = {
            TextButton(onClick = alOcultar) {
                Text("Aceptar", color = MaterialTheme.colorScheme.primary)
            }
        },
        containerColor = MaterialTheme.colorScheme.surface
    )
}

@Composable
fun DialogoResumen(libroVista: LibroVista, alOcultar: () -> Unit) {
    val (mensajeDescuento, valorColor) = libroVista.obtenerMensajeDescuento()
    val color = androidx.compose.ui.graphics.Color(valorColor)

    AlertDialog(
        onDismissRequest = alOcultar,
        title = {
            Text("Resumen de Compra", color = MaterialTheme.colorScheme.primary)
        },
        text = {
            Column {
                Text("Subtotal: S/. ${"%.2f".format(libroVista.subtotal.value)}")
                Text("Descuento (${libroVista.porcentajeDescuento.value}%): S/. ${"%.2f".format(libroVista.descuento.value)}")
                Text(
                    "Total a pagar: S/. ${"%.2f".format(libroVista.total.value)}",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(mensajeDescuento, color = color, fontWeight = FontWeight.Medium)
            }
        },
        confirmButton = {
            Button(
                onClick = alOcultar,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Aceptar")
            }
        },
        containerColor = MaterialTheme.colorScheme.surface
    )
}

@Composable
fun DialogoLimpiezaCarrito(libroVista: LibroVista) {
    AlertDialog(
        onDismissRequest = { libroVista.ocultarDialogoLimpieza() },
        title = { Text("Limpiar Carrito") },
        text = { Text("¿Está seguro de limpiar el carrito? Esta acción no se puede deshacer.") },
        confirmButton = {
            TextButton(
                onClick = { libroVista.limpiarCarrito() }
            ) {
                Text("Limpiar", color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = {
            TextButton(onClick = { libroVista.ocultarDialogoLimpieza() }) {
                Text("Cancelar", color = MaterialTheme.colorScheme.primary)
            }
        },
        containerColor = MaterialTheme.colorScheme.surface
    )
}

@Composable
fun DialogoEliminarLibro(libroVista: LibroVista, libro: Libro) {
    AlertDialog(
        onDismissRequest = { libroVista.ocultarDialogoEliminar() },
        title = { Text("Eliminar Libro") },
        text = { Text("¿Eliminar '${libro.titulo}' del carrito?") },
        confirmButton = {
            TextButton(
                onClick = { libroVista.confirmarEliminarLibro() }
            ) {
                Text("Eliminar", color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = {
            TextButton(onClick = { libroVista.ocultarDialogoEliminar() }) {
                Text("Cancelar", color = MaterialTheme.colorScheme.primary)
            }
        },
        containerColor = MaterialTheme.colorScheme.surface
    )
}