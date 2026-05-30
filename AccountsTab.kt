package com.ejemplo.confin.views

import com.ejemplo.confin.models.Cuenta
import com.ejemplo.confin.network.FirebaseService
import javafx.geometry.Insets
import javafx.scene.control.*
import javafx.scene.layout.GridPane
import javafx.scene.layout.HBox
import javafx.scene.layout.VBox
import javafx.geometry.Pos

class AccountsTab : HBox() {
    private val listView = ListView<Cuenta>()

    init {
        padding = Insets(20.0)
        spacing = 30.0
        alignment = Pos.CENTER // Centrado general interno
        listView.prefWidth = 320.0
        actualizarLista()

        val gridForm = GridPane().apply {
            hgap = 10.0; vgap = 10.0
            alignment = Pos.CENTER
        }
        val txtNombre = TextField()
        val cbTipo = ComboBox<String>().apply { items.addAll("Tarjeta de Crédito", "Débito", "Efectivo") }
        val txtBalance = TextField()
        val btnGuardar = Button("Guardar Cuenta")
        val btnEliminar = Button("Eliminar").apply { styleClass.add("button-danger") }

        gridForm.add(Label("Nombre Cuenta:"), 0, 0); gridForm.add(txtNombre, 1, 0)
        gridForm.add(Label("Tipo:"), 0, 1); gridForm.add(cbTipo, 1, 1)
        gridForm.add(Label("Balance Inicial:"), 0, 2); gridForm.add(txtBalance, 1, 2)
        gridForm.add(btnGuardar, 0, 3); gridForm.add(btnEliminar, 1, 3)

        val vBoxIzquierda = VBox(10.0, Label("Cuentas Registradas").apply { styleClass.add("label-title") }, listView).apply { alignment = Pos.CENTER }
        val vBoxDerecha = VBox(10.0, Label("Editor de Parámetros").apply { styleClass.add("label-title") }, gridForm).apply { alignment = Pos.CENTER }

        children.addAll(vBoxIzquierda, vBoxDerecha)

        listView.selectionModel.selectedItemProperty().addListener { _, _, c ->
            if (c != null) {
                txtNombre.text = c.nombre
                cbTipo.value = c.tipo
                txtBalance.text = c.balance.toString()
            }
        }

        btnGuardar.setOnAction {
            if (txtNombre.text.trim().isEmpty() || cbTipo.value == null || txtBalance.text.trim().isEmpty()) {
                val alert = Alert(Alert.AlertType.WARNING, "No se puede guardar una cuenta con campos en blanco.")
                alert.headerText = "Validación Incompleta"
                alert.showAndWait()
            } else {
                val sel = listView.selectionModel.selectedItem
                if (sel != null) {
                    sel.nombre = txtNombre.text.trim()
                    sel.tipo = cbTipo.value
                    sel.balance = txtBalance.text.toDoubleOrNull() ?: 0.0
                    FirebaseService.guardarCuenta(sel)
                } else {
                    val nueva = Cuenta(
                        (FirebaseService.cuentas.size + 1).toString(),
                        txtNombre.text.trim(),
                        cbTipo.value,
                        txtBalance.text.toDoubleOrNull() ?: 0.0,
                        FirebaseService.usuarioLogueado?.usuario ?: "Desconocido"
                    )
                    FirebaseService.guardarCuenta(nueva)
                }
                actualizarLista()
                limpiar(txtNombre, cbTipo, txtBalance)
            }
        }

        btnEliminar.setOnAction {
            listView.selectionModel.selectedItem?.let {
                FirebaseService.eliminarCuenta(it)
                actualizarLista()
                limpiar(txtNombre, cbTipo, txtBalance)
            } ?: Alert(Alert.AlertType.WARNING, "Por favor, seleccione un elemento de la lista para eliminarlo.").showAndWait()
        }
    }

    private fun actualizarLista() {
        listView.items.clear()
        listView.items.addAll(FirebaseService.cuentas)
    }

    private fun limpiar(t: TextField, c: ComboBox<String>, b: TextField) {
        t.clear(); c.value = null; b.clear()
    }
}