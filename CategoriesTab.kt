package com.ejemplo.confin.views

import com.ejemplo.confin.models.Categoria
import com.ejemplo.confin.network.FirebaseService
import javafx.geometry.Insets
import javafx.scene.control.*
import javafx.scene.layout.HBox
import javafx.scene.layout.VBox
import javafx.geometry.Pos
import java.util.UUID

class CategoriesTab : HBox() {
    private val listView = ListView<Categoria>()

    init {
        padding = Insets(20.0)
        spacing = 25.0
        alignment = Pos.CENTER
        listView.prefWidth = 300.0
        actualizarLista()

        val txtNombre = TextField()
        val btnGuardar = Button("Guardar Categoría")
        val btnEliminar = Button("Eliminar").apply { styleClass.add("button-danger") }

        val form = VBox(10.0,
            Label("Nombre de la Categoría:"),
            txtNombre,
            HBox(10.0, btnGuardar, btnEliminar).apply { alignment = Pos.CENTER }
        ).apply { alignment = Pos.CENTER }

        val vBoxIzquierda = VBox(10.0, Label("Categorías Disponibles").apply { styleClass.add("label-title") }, listView).apply { alignment = Pos.CENTER }
        val vBoxDerecha = VBox(10.0, Label("Administrar Categoría").apply { styleClass.add("label-title") }, form).apply { alignment = Pos.CENTER }

        children.addAll(vBoxIzquierda, vBoxDerecha)

        listView.selectionModel.selectedItemProperty().addListener { _, _, cat ->
            if (cat != null) txtNombre.text = cat.nombre
        }

        btnGuardar.setOnAction {
            val texto = txtNombre.text.trim()
            if (texto.isEmpty()) {
                Alert(Alert.AlertType.WARNING, "El nombre de la categoría no puede estar vacío.").showAndWait()
            } else {
                val sel = listView.selectionModel.selectedItem
                if (sel != null) {
                    sel.nombre = texto
                    FirebaseService.guardarCategoria(sel)
                } else {
                    // SOLUCIÓN: Usamos un UUID único para que no se limite a 2 registros ni se sobreescriban
                    val nueva = Categoria(UUID.randomUUID().toString(), texto)
                    FirebaseService.guardarCategoria(nueva)
                }
                actualizarLista()
                txtNombre.clear()
                listView.selectionModel.clearSelection()
            }
        }

        btnEliminar.setOnAction {
            listView.selectionModel.selectedItem?.let {
                FirebaseService.eliminarCategoria(it)
                actualizarLista()
                txtNombre.clear()
            } ?: Alert(Alert.AlertType.WARNING, "Seleccione una categoría para eliminar.").showAndWait()
        }
    }

    private fun actualizarLista() {
        listView.items.clear()
        listView.items.addAll(FirebaseService.categorias)
    }
}