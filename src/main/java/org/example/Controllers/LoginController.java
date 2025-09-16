package org.example.Controllers;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.example.Contactos;
import org.example.utils.Supabase;

public class LoginController {

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    private Supabase client = new Supabase(); // tu clase Supabase

    @FXML
    private void login() {
        String email = emailField.getText();
        String pass = passwordField.getText();

        if (client.login(email, pass)) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION, "Login exitoso!");
            alert.showAndWait();

            // Cierra la ventana de login
            Stage stage = (Stage) emailField.getScene().getWindow();
            stage.close();

            // Abre ventana de contactos
            try {
                new Contactos(client).start(new Stage());
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            Alert alert = new Alert(Alert.AlertType.ERROR, "Login fallido");
            alert.showAndWait();
        }
    }
}
