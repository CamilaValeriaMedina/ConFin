package com.ejemplo.confin.views

import com.ejemplo.confin.models.Categoria
import com.ejemplo.confin.network.FirebaseService
import javafx.geometry.Insets
import javafx.scene.control.*
import javafx.scene.layout.VBox
import java.time.LocalDate
import javafx.geometry.Pos

class ReportsTab : VBox() {
    private val cbCat = ComboBox<Categoria>()

    init {
        padding = Insets(20.0)
        spacing = 15.0
        alignment = Pos.CENTER // Centrado visual moderno

        val dpInicio = DatePicker(LocalDate.now().minusMonths(1))
        val dpFin = DatePicker(LocalDate.now())
        val btnExportarTodo = Button("Exportar Reporte Filtrado (Simulación PDF)")
        val btnExportarGastos = Button("Exportar Gastos con Recibos (Simulación PDF)")

        recargarCategorias()

        children.addAll(
            Label("Módulo de Reportes de Transacciones").apply { styleClass.add("label-title") },
            Label("Fecha Inicio:"), dpInicio,
            Label("Fecha Fin:"), dpFin,
            Label("Filtrar por Categoría (Opcional):"), cbCat,
            btnExportarTodo, btnExportarGastos
        )

        btnExportarTodo.setOnAction {
            val catSeleccionada = cbCat.value?.nombre ?: "Todas"
            Alert(
                Alert.AlertType.INFORMATION,
                "Reporte generado exitosamente para el periodo ${dpInicio.value} al ${dpFin.value}.\nFiltro aplicado: $catSeleccionada"
            ).apply {
                headerText = "Reporte Compilado"
            }.showAndWait()
        }

        btnExportarGastos.setOnAction {
            Alert(Alert.AlertType.INFORMATION, "Reporte de Gastos con comprobantes adjuntos exportado correctamente.").showAndWait()
        }
    }
    fun recargarCategorias() {
        cbCat.items.clear()
        cbCat.items.addAll(FirebaseService.categorias)
    }
}