package com.ejemplo.confin.views

import com.ejemplo.confin.network.FirebaseService
import javafx.geometry.Insets
import javafx.scene.chart.BarChart
import javafx.scene.chart.CategoryAxis
import javafx.scene.chart.NumberAxis
import javafx.scene.chart.XYChart
import javafx.scene.control.Button
import javafx.scene.control.Label
import javafx.scene.layout.VBox
import java.time.LocalDate

class DashboardTab : VBox() {
    private val lblBalance = Label()
    private val lblGastos = Label()
    private val xAxis = CategoryAxis()
    private val yAxis = NumberAxis()
    private val bc = BarChart(xAxis, yAxis)

    init {
        padding = Insets(15.0)
        spacing = 15.0

        bc.title = "Ingresos vs Gastos"
        xAxis.label = "Tipo"
        yAxis.label = "Monto Total"

        val btnRecargar = Button("Actualizar Datos")
        children.addAll(lblBalance, lblGastos, bc, btnRecargar)

        calcularMetricas()

        btnRecargar.setOnAction {
            FirebaseService.cargarDatosIniciales()
            calcularMetricas()
        }
    }

    private fun calcularMetricas() {
        val mesActual = LocalDate.now().monthValue
        val anioActual = LocalDate.now().year

        val balanceTotal = FirebaseService.cuentas.sumOf { it.balance }
        val totalGastosMes = FirebaseService.transacciones
            .filter { it.tipo == "Gasto" && LocalDate.parse(it.fecha).monthValue == mesActual && LocalDate.parse(it.fecha).year == anioActual }
            .sumOf { it.monto }

        lblBalance.text = "Balance General de Cuentas: \$${balanceTotal}"
        lblGastos.text = "Gastos Totales del Mes Corriente: \$${totalGastosMes}"

        bc.data.clear()
        val series = XYChart.Series<String, Number>()
        series.name = "Finanzas del Periodo Actual"

        val totalIngresos = FirebaseService.transacciones.filter { it.tipo == "Ingreso" }.sumOf { it.monto }
        val totalGastosTotales = FirebaseService.transacciones.filter { it.tipo == "Gasto" }.sumOf { it.monto }

        series.data.add(XYChart.Data("Ingresos", totalIngresos))
        series.data.add(XYChart.Data("Gastos", totalGastosTotales))
        bc.data.add(series)
    }
}