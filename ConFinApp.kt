package com.ejemplo.confin

import javafx.application.Application
import javafx.fxml.FXMLLoader
import javafx.scene.Scene
import javafx.stage.Stage
import com.ejemplo.confin.network.FirebaseService
import com.ejemplo.confin.views.LoginView

class ConFinApp : Application() {
    override fun start(primaryStage: Stage) {
        FirebaseService.cargarDatosIniciales()
        LoginView(primaryStage).show()
    }
}

fun main() {
    Application.launch(ConFinApp::class.java)
}
  
