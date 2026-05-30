package com.ejemplo.confin.views

import com.ejemplo.confin.models.Categoria
import com.ejemplo.confin.models.Presupuesto
import com.ejemplo.confin.network.FirebaseService
import javafx.geometry.Insets
import javafx.scene.control.*
import javafx.scene.layout.GridPane
import javafx.scene.layout.HBox
import javafx.scene.layout.VBox
import java.util.UUID

class BudgetsTab : HBox() {
    private val listView = ListView<Presupuesto>()

    private val cbCategoria = ComboBox<Categoria>()

    init {
        padding = Insets(15.0)
        spacing = 15.0
        listView.prefWidth = 350.0
        actualizarLista()

        val grid = GridPane().apply { hgap = 10.0; vgap = 10.0 }
        val txtMes = TextField()
        val txtAnio = TextField()
        val txtLimite = TextField()
        val btnGuardar = Button("Establecer Presupuesto")

        recargarCategorias()

        grid.add(Label("Categoría:"), 0, 0); grid.add(cbCategoria, 1, 0)
        grid.add(Label("Mes (1-12):"), 0, 1); grid.add(txtMes, 1, 1)
        grid.add(Label("Año:"), 0, 2); grid.add(txtAnio, 1, 2)
        grid.add(Label("Suma Límite:"), 0, 3); grid.add(txtLimite, 1, 3)
        grid.add(btnGuardar, 0, 4)

        children.addAll(
            VBox(10.0, Label("Presupuestos Mensuales"), listView),
            VBox(10.0, Label("Configuración"), grid)
        )

        btnGuardar.setOnAction {
            val cat = cbCategoria.value
            val mesTexto = txtMes.text.trim()
            val anioTexto = txtAnio.text.trim()
            val limiteTexto = txtLimite.text.trim()

            if (cat == null || mesTexto.isEmpty() || anioTexto.isEmpty() || limiteTexto.isEmpty()) {
                val alert = Alert(Alert.AlertType.WARNING, "Por favor, complete todos los campos para establecer el presupuesto.")
                alert.headerText = "Campos Incompletos"
                alert.showAndWait()
            } else {
                val m = mesTexto.toIntOrNull() ?: 1
                val a = anioTexto.toIntOrNull() ?: 2026
                val lim = limiteTexto.toDoubleOrNull() ?: 0.0

                val sel = listView.selectionModel.selectedItem
                if (sel != null) {
                    // Si hay un elemento seleccionado, modificamos el existente
                    sel.categoriaId = cat.id
                    sel.mes = m
                    sel.anio = a
                    sel.sumaLimite = lim
                    FirebaseService.guardarPresupuesto(sel)
                } else {
                    val idUnico = UUID.randomUUID().toString()
                    val nueva = Presupuesto(idUnico, cat.id, m, a, lim)
                    FirebaseService.guardarPresupuesto(nueva)
                }

                actualizarLista()

                txtMes.clear()
                txtAnio.clear()
                txtLimite.clear()
                cbCategoria.value = null
                listView.selectionModel.clearSelection()
            }
        }

        listView.selectionModel.selectedItemProperty().addListener { _, _, p ->
            if (p != null) {
                cbCategoria.value = FirebaseService.categorias.find { it.id == p.categoriaId }
                txtMes.text = p.mes.toString()
                txtAnio.text = p.anio.toString()
                txtLimite.text = p.sumaLimite.toString()
            }
        }
    }

    private fun actualizarLista() {
        listView.items.clear()
        listView.items.addAll(FirebaseService.presupuestos)
    }

    fun recargarCategorias() {
        cbCategoria.items.clear()
        cbCategoria.items.addAll(FirebaseService.categorias)
    }
}