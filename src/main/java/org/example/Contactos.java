package org.example;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import org.example.models.contacto;
import org.example.utils.Supabase;

public class Contactos extends javafx.application.Application {

    private TableView<contacto> table;
    private ObservableList<contacto> contactos;
    private Supabase client;

    public Contactos(Supabase client) {
        this.client = client;
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Gestión de Contactos");

        table = new TableView<>();
        TableColumn<contacto, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<contacto, String> nombreCol = new TableColumn<>("Nombre");
        nombreCol.setCellValueFactory(new PropertyValueFactory<>("nombre"));

        TableColumn<contacto, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(new PropertyValueFactory<>("email"));

        TableColumn<contacto, String> telefonoCol = new TableColumn<>("Teléfono");
        telefonoCol.setCellValueFactory(new PropertyValueFactory<>("telefono"));

        table.getColumns().addAll(idCol, nombreCol, emailCol, telefonoCol);

        contactos = FXCollections.observableArrayList(client.obtenerContactos());
        table.setItems(contactos);

        Button btnAgregar = new Button("Agregar");
        Button btnEditar = new Button("Editar");
        Button btnEliminar = new Button("Eliminar");
        Button btnActualizar = new Button("Actualizar");

        btnAgregar.setOnAction(e -> dialogAgregar());
        btnEditar.setOnAction(e -> dialogEditar());
        btnEliminar.setOnAction(e -> eliminarContacto());
        btnActualizar.setOnAction(e -> actualizarTabla());

        HBox botones = new HBox(10, btnAgregar, btnEditar, btnEliminar, btnActualizar);
        botones.setPadding(new Insets(10));

        BorderPane root = new BorderPane();
        root.setCenter(table);
        root.setBottom(botones);

        Scene scene = new Scene(root, 600, 400);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void dialogAgregar() {
        Stage dialog = new Stage();
        dialog.setTitle("Agregar Contacto");

        GridPane grid = crearFormulario(new contacto(0,"","",""));

        Button btnGuardar = new Button("Guardar");
        btnGuardar.setOnAction(e -> {
            TextField nombreField = (TextField) grid.lookup("#nombre");
            TextField emailField = (TextField) grid.lookup("#email");
            TextField telefonoField = (TextField) grid.lookup("#telefono");

            contacto c = new contacto(0, nombreField.getText(), emailField.getText(), telefonoField.getText());
            client.agregarContacto(c);
            actualizarTabla();
            dialog.close();
        });

        grid.add(btnGuardar, 1, 3);
        Scene scene = new Scene(grid, 300, 200);
        dialog.setScene(scene);
        dialog.show();
    }

    private void dialogEditar() {
        contacto seleccionado = table.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta("Seleccione un contacto para editar.");
            return;
        }

        Stage dialog = new Stage();
        dialog.setTitle("Editar Contacto");

        GridPane grid = crearFormulario(seleccionado);

        Button btnGuardar = new Button("Guardar");
        btnGuardar.setOnAction(e -> {
            TextField nombreField = (TextField) grid.lookup("#nombre");
            TextField emailField = (TextField) grid.lookup("#email");
            TextField telefonoField = (TextField) grid.lookup("#telefono");

            seleccionado.setNombre(nombreField.getText());
            seleccionado.setEmail(emailField.getText());
            seleccionado.setTelefono(telefonoField.getText());

            client.editarContacto(seleccionado);
            actualizarTabla();
            dialog.close();
        });

        grid.add(btnGuardar, 1, 3);
        Scene scene = new Scene(grid, 300, 200);
        dialog.setScene(scene);
        dialog.show();
    }

    private GridPane crearFormulario(contacto c) {
        GridPane grid = new GridPane();
        grid.setPadding(new Insets(10));
        grid.setVgap(10);
        grid.setHgap(10);

        Label lblNombre = new Label("Nombre:");
        TextField nombreField = new TextField(c.getNombre());
        nombreField.setId("nombre");

        Label lblEmail = new Label("Email:");
        TextField emailField = new TextField(c.getEmail());
        emailField.setId("email");

        Label lblTelefono = new Label("Teléfono:");
        TextField telefonoField = new TextField(c.getTelefono());
        telefonoField.setId("telefono");

        grid.add(lblNombre, 0, 0);
        grid.add(nombreField, 1, 0);
        grid.add(lblEmail, 0, 1);
        grid.add(emailField, 1, 1);
        grid.add(lblTelefono, 0, 2);
        grid.add(telefonoField, 1, 2);

        return grid;
    }

    private void eliminarContacto() {
        contacto seleccionado = table.getSelectionModel().getSelectedItem();
        if (seleccionado != null) {
            client.eliminarContacto(seleccionado.getId());
            actualizarTabla();
        } else {
            mostrarAlerta("Seleccione un contacto para eliminar.");
        }
    }

    private void actualizarTabla() {
        contactos.setAll(client.obtenerContactos());
    }

    private void mostrarAlerta(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Información");
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
