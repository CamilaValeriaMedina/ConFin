package com.ejemplo.confin.views

import javafx.scene.control.Tab
import javafx.scene.control.TabPane

class MainTabs : TabPane() {
    init {
        tabClosingPolicy = TabClosingPolicy.UNAVAILABLE

        val transaccionesTabContent = TransactionsTab()
        val presupuestosTabContent = BudgetsTab()
        val reportesTabContent = ReportsTab()

        val tabDashboard = Tab("Dashboard", DashboardTab())
        val tabUsuarios = Tab("Usuarios", UsersTab())
        val tabCuentas = Tab("Cuentas", AccountsTab())
        val tabCategorias = Tab("Categorías", CategoriesTab())
        val tabTransacciones = Tab("Transacciones", transaccionesTabContent)
        val tabPresupuestos = Tab("Presupuestos", presupuestosTabContent)
        val tabReportes = Tab("Reportes", reportesTabContent)

        tabTransacciones.setOnSelectionChanged {
            if (tabTransacciones.isSelected) {
                transaccionesTabContent.recargarCombos()
            }
        }

        tabPresupuestos.setOnSelectionChanged {
            if (tabPresupuestos.isSelected) {
                presupuestosTabContent.recargarCategorias()
            }
        }

        tabReportes.setOnSelectionChanged {
            if (tabReportes.isSelected) {
                reportesTabContent.recargarCategorias()
            }
        }

        tabs.addAll(
            tabDashboard,
            tabUsuarios,
            tabCuentas,
            tabCategorias,
            tabTransacciones,
            tabPresupuestos,
            tabReportes
        )
    }
}