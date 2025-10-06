package com.example.libromundo2

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel

class LibroVista : ViewModel() {

    // Estado del carrito
    private val _libros = mutableStateListOf<Libro>()
    val libros: List<Libro> get() = _libros

    // Estado de entrada
    var libroTitulo = mutableStateOf("")
        private set
    var libroPrecio = mutableStateOf("")
        private set
    var libroCantidad = mutableStateOf("")
        private set
    var categoriaSeleccionada = mutableStateOf("")
        private set

    // Estado de cálculos
    var subtotal = mutableStateOf(0.0)
        private set
    var descuento = mutableStateOf(0.0)
        private set
    var total = mutableStateOf(0.0)
        private set
    var porcentajeDescuento = mutableStateOf(0)
        private set

    var mostrarResumenHabilitado = mutableStateOf(false)
        private set

    // Estado de diálogos
    var mostrarDialogoError = mutableStateOf(false)
        private set
    var mensajeError = mutableStateOf("")
        private set
    var mostrarDialogoLimpieza = mutableStateOf(false)
        private set
    var mostrarDialogoEliminar = mutableStateOf(false)
        private set
    var libroAEliminar = mutableStateOf<Libro?>(null)
        private set

    // Estado de Snackbars
    var mostrarSnackbarExito = mutableStateOf(false)
        private set
    var mostrarSnackbarInfo = mutableStateOf(false)
        private set
    var mostrarSnackbarAdvertencia = mutableStateOf(false)
        private set
    var mostrarSnackbarDescuento = mutableStateOf(false)
        private set

    var mensajeSnackbar = mutableStateOf("")
        private set
    var colorSnackbar = mutableStateOf(0xFF6750A4L)
        private set

    // Tabla de descuentos
    private val tablaDescuentos = mapOf(
        1 to 0, 2 to 0, 3 to 10, 4 to 10,
        5 to 15, 6 to 15, 7 to 20, 8 to 20
    )

    // Métodos para actualizar estado
    fun actualizarTituloLibro(valor: String) { libroTitulo.value = valor }
    fun actualizarPrecioLibro(valor: String) { libroPrecio.value = valor }
    fun actualizarCantidadLibro(valor: String) { libroCantidad.value = valor }
    fun actualizarCategoriaSeleccionada(valor: String) { categoriaSeleccionada.value = valor }

    fun agregarLibroAlCarrito() {
        // Validaciones
        when {
            libroTitulo.value.isBlank() -> {
                mostrarError("Por favor ingrese el título del libro")
                return
            }
            libroPrecio.value.toDoubleOrNull() == null || libroPrecio.value.toDouble() <= 0 -> {
                mostrarError("El precio debe ser mayor a 0")
                return
            }
            libroCantidad.value.toIntOrNull() == null || libroCantidad.value.toInt() <= 0 -> {
                mostrarError("La cantidad debe ser mayor a 0")
                return
            }
            categoriaSeleccionada.value.isBlank() -> {
                mostrarError("Por favor seleccione una categoría")
                return
            }
        }

        val precio = libroPrecio.value.toDouble()
        val cantidad = libroCantidad.value.toInt()
        val subtotalLibro = precio * cantidad

        val nuevoLibro = Libro(
            id = _libros.size + 1,
            titulo = libroTitulo.value,
            precio = precio,
            cantidad = cantidad,
            categoria = categoriaSeleccionada.value,
            subtotal = subtotalLibro
        )

        _libros.add(nuevoLibro)
        mostrarSnackbarExito("Libro agregado al carrito")

        // Limpiar campos
        libroTitulo.value = ""
        libroPrecio.value = ""
        libroCantidad.value = ""
    }

    fun calcularTotal() {
        if (_libros.isEmpty()) {
            mostrarError("No hay libros en el carrito")
            return
        }

        subtotal.value = _libros.sumOf { it.subtotal }
        val totalLibros = _libros.sumOf { it.cantidad }

        porcentajeDescuento.value = when {
            totalLibros >= 9 -> 20 // Más de 8 libros: 20%
            else -> tablaDescuentos[totalLibros] ?: 0
        }

        descuento.value = subtotal.value * porcentajeDescuento.value / 100
        total.value = subtotal.value - descuento.value
        mostrarResumenHabilitado.value = true

        mostrarSnackbarDescuento()
    }

    fun limpiarCarrito() {
        _libros.clear()
        reiniciarCalculos()
        limpiarCampos()
        mostrarResumenHabilitado.value = false
        mostrarSnackbarInfo("Carrito limpiado")
    }

    fun solicitarEliminarLibro(libro: Libro) {
        libroAEliminar.value = libro
        mostrarDialogoEliminar.value = true
    }

    fun confirmarEliminarLibro() {
        libroAEliminar.value?.let { libro ->
            _libros.remove(libro)
            mostrarSnackbarAdvertencia("Libro eliminado del carrito")

            if (_libros.isNotEmpty()) {
                calcularTotal()
            } else {
                reiniciarCalculos()
                mostrarResumenHabilitado.value = false
            }
        }
        libroAEliminar.value = null
        mostrarDialogoEliminar.value = false
    }

    private fun reiniciarCalculos() {
        subtotal.value = 0.0
        descuento.value = 0.0
        total.value = 0.0
        porcentajeDescuento.value = 0
    }

    private fun limpiarCampos() {
        libroTitulo.value = ""
        libroPrecio.value = ""
        libroCantidad.value = ""
        categoriaSeleccionada.value = ""
    }

    private fun mostrarError(mensaje: String) {
        mensajeError.value = mensaje
        mostrarDialogoError.value = true
    }

    // Métodos Snackbars
    private fun mostrarSnackbarExito(mensaje: String) {
        mensajeSnackbar.value = mensaje
        colorSnackbar.value = 0xFF4CAF50 // Verde
        mostrarSnackbarExito.value = true
    }

    private fun mostrarSnackbarInfo(mensaje: String) {
        mensajeSnackbar.value = mensaje
        colorSnackbar.value = 0xFF2196F3 // Azul
        mostrarSnackbarInfo.value = true
    }

    private fun mostrarSnackbarAdvertencia(mensaje: String) {
        mensajeSnackbar.value = mensaje
        colorSnackbar.value = 0xFFFF9800 // Naranja
        mostrarSnackbarAdvertencia.value = true
    }

    private fun mostrarSnackbarDescuento() {
        val (mensaje, color) = obtenerMensajeDescuento()
        mensajeSnackbar.value = mensaje
        colorSnackbar.value = color
        mostrarSnackbarDescuento.value = true
    }

    // Métodos para ocultar Snackbars
    fun ocultarSnackbarExito() {
        mostrarSnackbarExito.value = false
    }

    fun ocultarSnackbarInfo() {
        mostrarSnackbarInfo.value = false
    }

    fun ocultarSnackbarAdvertencia() {
        mostrarSnackbarAdvertencia.value = false
    }

    fun ocultarSnackbarDescuento() {
        mostrarSnackbarDescuento.value = false
    }

    fun obtenerMensajeDescuento(): Pair<String, Long> {
        return when (porcentajeDescuento.value) {
            0 -> Pair("No hay descuento aplicado", 0xFF808080) // Gris
            10 -> Pair("¡Genial! Ahorraste S/. ${"%.2f".format(descuento.value)}", 0xFF4CAF50) // Verde
            15 -> Pair("¡Excelente! Ahorraste S/. ${"%.2f".format(descuento.value)}", 0xFF2196F3) // Azul
            20 -> Pair("¡Increíble! Ahorraste S/. ${"%.2f".format(descuento.value)}", 0xFFFFD700) // Dorado
            else -> Pair("No hay descuento aplicado", 0xFF808080)
        }
    }

    fun ocultarError() {
        mostrarDialogoError.value = false
    }

    fun ocultarDialogoLimpieza() {
        mostrarDialogoLimpieza.value = false
    }

    fun ocultarDialogoEliminar() {
        mostrarDialogoEliminar.value = false
        libroAEliminar.value = null
    }
}

