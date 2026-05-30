package com.ejemplo.confin.views

import javafx.scene.Scene
import javafx.stage.Stage

class MainView(private val stage: Stage) {
    fun show() {
        val scene = Scene(MainTabs(), 980.0, 680.0)

        val cssResource = javaClass.getResource("/styles.css")
        if (cssResource != null) {
            scene.stylesheets.add(cssResource.toExternalForm())
        } else {
            println("⚠️ ADVERTENCIA: No se pudo inyectar styles.css al layout principal.")
        }

        stage.scene = scene
        stage.title = "ControlFin - Panel de Operaciones"
        stage.centerOnScreen()
        stage.show()
    }
}