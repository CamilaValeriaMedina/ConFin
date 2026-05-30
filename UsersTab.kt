package com.ejemplo.confin.views

import com.ejemplo.confin.models.Usuario
import com.ejemplo.confin.network.FirebaseService
import javafx.geometry.Insets
import javafx.scene.control.*
import javafx.scene.image.Image
import javafx.scene.image.ImageView
import javafx.scene.layout.HBox
import javafx.scene.layout.VBox
import java.io.File

class UsersTab : HBox() {
    private val listView = ListView<Usuario>()
    private val detailsArea = TextArea()
    private val imageView = ImageView()

    init {
        padding = Insets(15.0)
        spacing = 15.0
        listView.prefWidth = 250.0
        actualizarLista()

        val btnEliminar = Button("Eliminar")
        detailsArea.isEditable = false
        detailsArea.prefWidth = 400.0
        imageView.fitWidth = 150.0
        imageView.fitHeight = 150.0
        imageView.isPreserveRatio = true

        children.addAll(VBox(10.0, Label("Lista de Usuarios"), listView, btnEliminar), VBox(10.0, Label("Detalles e Imagen"), detailsArea, imageView))

        listView.selectionModel.selectedItemProperty().addListener { _, _, nuevo ->
            if (nuevo != null) {
                detailsArea.text = """
                    Usuario: ${nuevo.usuario}
                    Nombre: ${nuevo.nombreCompleto}
                    Dirección: ${nuevo.calle}, ${nuevo.ciudad}, ${nuevo.estado}, ${nuevo.pais}. CP: ${nuevo.cp}
                    Teléfono: ${nuevo.telefono}
                    RFC: ${nuevo.rfc}
                    Email: ${nuevo.mail}
                    Género: ${nuevo.genero}
                """.trimIndent()
                if (nuevo.fotoUrl.isNotEmpty() && File(nuevo.fotoUrl).exists()) {
                    imageView.image = Image(File(nuevo.fotoUrl).toURI().toString())
                } else {
                    imageView.image = null
                }
            }
        }

        btnEliminar.setOnAction {
            listView.selectionModel.selectedItem?.let {
                FirebaseService.eliminarUsuario(it)
                actualizarLista()
                detailsArea.clear()
                imageView.image = null
            }
        }
    }

    private fun actualizarLista() {
        listView.items.clear()
        listView.items.addAll(FirebaseService.usuarios)
    }
}