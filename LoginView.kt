package com.ejemplo.confin.views

import com.ejemplo.confin.models.Usuario
import com.ejemplo.confin.network.FirebaseService
import javafx.geometry.Insets
import javafx.geometry.Pos
import javafx.scene.Scene
import javafx.scene.control.*
import javafx.scene.layout.GridPane
import javafx.stage.Stage

class LoginView(private val stage: Stage) {

    fun show() {
        val grid = GridPane().apply {
            hgap = 12.0
            vgap = 12.0
            padding = Insets(25.0)
            alignment = Pos.CENTER
        }

        val txtUser = TextField()
        val txtPass = PasswordField()
        val btnLogin = Button("Iniciar Sesión")
        val btnRegister = Button("Registrarse")

        val lblTitulo = Label("ControlFin").apply { styleClass.add("label-title") }

        grid.add(lblTitulo, 0, 0, 2, 1)
        GridPane.setHalignment(lblTitulo, javafx.geometry.HPos.CENTER)

        grid.add(Label("Usuario / Email:"), 0, 1)
        grid.add(txtUser, 1, 1)
        grid.add(Label("Contraseña:"), 0, 2)
        grid.add(txtPass, 1, 2)
        grid.add(btnLogin, 0, 3)
        grid.add(btnRegister, 1, 3)

        // Acción de Login con alertas integradas
        btnLogin.setOnAction {
            val userText = txtUser.text.trim()
            val passText = txtPass.text.trim()

            if (userText.isEmpty() || passText.isEmpty()) {
                val alert = Alert(Alert.AlertType.WARNING, "Por favor, complete todos los campos de acceso.")
                alert.headerText = "Campos Vacíos"
                alert.showAndWait()
            } else {
                val user = FirebaseService.usuarios.find {
                    (it.usuario.equals(userText, ignoreCase = true) || it.mail.equals(userText, ignoreCase = true)) && it.contrasena == passText
                }

                if (user != null) {
                    FirebaseService.usuarioLogueado = user
                    MainView(stage).show()
                } else {
                    val alert = Alert(Alert.AlertType.ERROR, "Usuario, Correo o Contraseña incorrectos. Intente nuevamente.")
                    alert.headerText = "Acceso Denegado"
                    alert.showAndWait()
                }
            }
        }

        btnRegister.setOnAction { showRegisterDialog() }

        val scene = Scene(grid, 450.0, 320.0)

        // Inyección de estilos con protección NullPointerException
        val cssResource = javaClass.getResource("/styles.css")
        if (cssResource != null) {
            scene.stylesheets.add(cssResource.toExternalForm())
        } else {
            println("⚠️ ADVERTENCIA: No se encontró el archivo styles.css en la ruta de recursos.")
        }

        stage.scene = scene
        stage.title = "ControlFin - Autenticación"
        stage.centerOnScreen()
        stage.show()
    }

    private fun showRegisterDialog() {
        val dialog = Dialog<Usuario>()
        dialog.title = "Registro de Nuevo Usuario"
        dialog.headerText = "Los campos con asterisco (*) son obligatorios"

        val cssResource = javaClass.getResource("/styles.css")
        if (cssResource != null) {
            dialog.dialogPane.stylesheets.add(cssResource.toExternalForm())
        }

        val btnRegistrarTipo = ButtonType("Registrar", ButtonBar.ButtonData.OK_DONE)
        dialog.dialogPane.buttonTypes.addAll(btnRegistrarTipo, ButtonType.CANCEL)

        val grid = GridPane().apply {
            hgap = 10.0
            vgap = 8.0
            padding = Insets(15.0)
            alignment = Pos.CENTER
        }

        val u = TextField(); val p = PasswordField(); val n = TextField()
        val cal = TextField(); val ciu = TextField(); val est = TextField()
        val pai = TextField(); val cp = TextField(); val tel = TextField()
        val rfc = TextField(); val mail = TextField(); val gen = TextField()

        grid.add(Label("Usuario * :"), 0, 0); grid.add(u, 1, 0)
        grid.add(Label("Contraseña * :"), 0, 1); grid.add(p, 1, 1)
        grid.add(Label("Nombre Completo * :"), 0, 2); grid.add(n, 1, 2)
        grid.add(Label("Calle:"), 0, 3); grid.add(cal, 1, 3)
        grid.add(Label("Ciudad:"), 0, 4); grid.add(ciu, 1, 4)
        grid.add(Label("Estado:"), 0, 5); grid.add(est, 1, 5)
        grid.add(Label("País:"), 0, 6); grid.add(pai, 1, 6)
        grid.add(Label("C.P.:"), 0, 7); grid.add(cp, 1, 7)
        grid.add(Label("Teléfono:"), 0, 8); grid.add(tel, 1, 8)
        grid.add(Label("RFC:"), 0, 9); grid.add(rfc, 1, 9)
        grid.add(Label("Email * :"), 0, 10); grid.add(mail, 1, 10)
        grid.add(Label("Género:"), 0, 11); grid.add(gen, 1, 11)

        dialog.dialogPane.content = grid

        dialog.setResultConverter { button ->
            if (button == btnRegistrarTipo) {
                if (u.text.trim().isEmpty() || p.text.trim().isEmpty() || n.text.trim().isEmpty() || mail.text.trim().isEmpty()) {
                    Usuario("", "", "", "", "", "", "", "", "", "", "", "")
                } else {
                    Usuario(u.text.trim(), p.text, n.text.trim(), cal.text.trim(), ciu.text.trim(), est.text.trim(), pai.text.trim(), cp.text.trim(), tel.text.trim(), rfc.text.trim(), mail.text.trim(), gen.text.trim())
                }
            } else null
        }

        val resultado = dialog.showAndWait()
        if (resultado.isPresent) {
            val usuarioCreado = resultado.get()
            if (usuarioCreado.usuario.isEmpty()) {
                val alert = Alert(Alert.AlertType.ERROR, "Faltaron llenar campos obligatorios (*). Registro cancelado.")
                alert.headerText = "Datos Incompletos"
                alert.showAndWait()
            } else {
                FirebaseService.guardarUsuario(usuarioCreado)
                val alert = Alert(Alert.AlertType.INFORMATION, "¡Registro completado con éxito! Ya puedes iniciar sesión.")
                alert.headerText = "Operación Exitosa"
                alert.showAndWait()
            }
        }
    }
}