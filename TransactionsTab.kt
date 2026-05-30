package com.ejemplo.confin.views

import com.ejemplo.confin.models.*
import com.ejemplo.confin.network.FirebaseService
import javafx.geometry.Insets
import javafx.scene.control.*
import javafx.scene.layout.GridPane
import javafx.scene.layout.HBox
import javafx.scene.layout.VBox
import java.time.LocalDate
import javafx.geometry.Pos
import java.util.UUID

class TransactionsTab : HBox() {
    private val listView = ListView<Transaccion>()

    private val cbCuenta = ComboBox<Cuenta>()
    private val cbCategoria = ComboBox<Categoria>()

    init {
        padding = Insets(20.0)
        spacing = 30.0
        alignment = Pos.CENTER
        listView.prefWidth = 360.0
        actualizarLista()

        val grid = GridPane().apply { hgap = 10.0; vgap = 10.0; alignment = Pos.CENTER }
        val txtMonto = TextField()
        val cbTipo = ComboBox<String>().apply { items.addAll("Gasto", "Ingreso") }
        val dpFecha = DatePicker(LocalDate.now())
        val txtObs = TextField()
        val btnGuardar = Button("Registrar Operación")
        val btnEliminar = Button("Eliminar").apply { styleClass.add("button-danger") }

        recargarCombos()

        grid.add(Label("Cuenta origen:"), 0, 0); grid.add(cbCuenta, 1, 0)
        grid.add(Label("Categoría:"), 0, 1); grid.add(cbCategoria, 1, 1)
        grid.add(Label("Monto total ($):"), 0, 2); grid.add(txtMonto, 1, 2)
        grid.add(Label("Tipo flujo:"), 0, 3); grid.add(cbTipo, 1, 3)
        grid.add(Label("Fecha:"), 0, 4); grid.add(dpFecha, 1, 4)
        grid.add(Label("Notas/Obs:"), 0, 5); grid.add(txtObs, 1, 5)
        grid.add(btnGuardar, 0, 6); grid.add(btnEliminar, 1, 6)

        val v1 = VBox(10.0, Label("Historial de Movimientos").apply { styleClass.add("label-title") }, listView).apply { alignment = Pos.CENTER }
        val v2 = VBox(10.0, Label("Formulario de Captura").apply { styleClass.add("label-title") }, grid).apply { alignment = Pos.CENTER }

        children.addAll(v1, v2)

        btnGuardar.setOnAction {
            if (cbCuenta.value == null || cbCategoria.value == null || txtMonto.text.trim().isEmpty() || cbTipo.value == null || dpFecha.value == null) {
                val alert = Alert(Alert.AlertType.WARNING, "No se puede procesar el flujo. Hay datos requeridos vacíos.")
                alert.headerText = "Campos Obligatorios"
                alert.showAndWait()
            } else {
                val monto = txtMonto.text.toDoubleOrNull() ?: 0.0
                val nueva = Transaccion(
                    UUID.randomUUID().toString(),
                    cbCuenta.value.id,
                    cbCategoria.value.id,
                    monto,
                    cbTipo.value,
                    dpFecha.value.toString(),
                    txtObs.text.trim()
                )
                FirebaseService.guardarTransaccion(nueva)
                actualizarLista()
                txtMonto.clear(); txtObs.clear()
            }
        }

        btnEliminar.setOnAction {
            listView.selectionModel.selectedItem?.let {
                FirebaseService.eliminarTransaccion(it)
                actualizarLista()
            } ?: Alert(Alert.AlertType.WARNING, "Seleccione un registro del historial para removerlo.").showAndWait()
        }
    }

    private fun actualizarLista() {
        listView.items.clear()
        listView.items.addAll(FirebaseService.transacciones)
    }

    fun recargarCombos() {
        cbCuenta.items.clear()
        cbCuenta.items.addAll(FirebaseService.cuentas)

        cbCategoria.items.clear()
        cbCategoria.items.addAll(FirebaseService.categorias)
    }
}