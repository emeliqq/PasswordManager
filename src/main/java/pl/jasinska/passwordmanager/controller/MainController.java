package pl.jasinska.passwordmanager.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import pl.jasinska.passwordmanager.model.PasswordEntry;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.geometry.Insets;
import pl.jasinska.passwordmanager.service.FileService;
import javafx.scene.control.Alert;

public class MainController {

    @FXML
    private PasswordEntry showEntryDialog(PasswordEntry entry) {
        Dialog<PasswordEntry> dialog = new Dialog<>();
        dialog.setTitle(entry == null ? "Dodaj hasło" : "Edytuj hasło");

        ButtonType saveButtonType = new ButtonType("Zapisz", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(10));

        TextField serviceField = new TextField();
        TextField loginField = new TextField();
        TextField passwordField = new TextField();

        Spinner<Integer> lengthSpinner = new Spinner<>(8, 32, 12);
        Button generateButton = new Button("Generuj hasło");

        generateButton.setOnAction(e ->
                passwordField.setText(
                        pl.jasinska.passwordmanager.service.PasswordGenerator
                                .generate(lengthSpinner.getValue())
                )
        );

        grid.add(new Label("Długość:"), 0, 3);
        grid.add(lengthSpinner, 1, 3);
        grid.add(generateButton, 1, 4);


        if (entry != null) {
            serviceField.setText(entry.getService());
            loginField.setText(entry.getLogin());
            passwordField.setText(entry.getPassword());
        }

        grid.add(new Label("Serwis:"), 0, 0);
        grid.add(serviceField, 1, 0);
        grid.add(new Label("Login:"), 0, 1);
        grid.add(loginField, 1, 1);
        grid.add(new Label("Hasło:"), 0, 2);
        grid.add(passwordField, 1, 2);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(button -> {
            if (button == saveButtonType) {
                return new PasswordEntry(
                        serviceField.getText(),
                        loginField.getText(),
                        passwordField.getText()
                );
            }
            return null;
        });

        return dialog.showAndWait().orElse(null);
    }

    @FXML
    private void removeEntry() {
        PasswordEntry selected = tableView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            data.remove(selected);
        }
    }

    @FXML
    private void addEntry() {
        PasswordEntry result = showEntryDialog(null);
        if (result != null) {
            data.add(result);
        }
    }

    @FXML
    private void editEntry() {
        PasswordEntry selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        PasswordEntry edited = showEntryDialog(selected);
        if (edited != null) {
            selected.serviceProperty().set(edited.getService());
            selected.loginProperty().set(edited.getLogin());
            selected.passwordProperty().set(edited.getPassword());
            tableView.refresh();
        }
    }

    @FXML
    private void moveUp() {
        int index = tableView.getSelectionModel().getSelectedIndex();
        if (index > 0) {
            PasswordEntry entry = data.remove(index);
            data.add(index - 1, entry);
            tableView.getSelectionModel().select(index - 1);
        }
    }

    @FXML
    private void moveDown() {
        int index = tableView.getSelectionModel().getSelectedIndex();
        if (index >= 0 && index < data.size() - 1) {
            PasswordEntry entry = data.remove(index);
            data.add(index + 1, entry);
            tableView.getSelectionModel().select(index + 1);
        }
    }

    @FXML
    private void togglePasswords() {
        showPasswords = !showPasswords;
        tableView.refresh();
    }

    @FXML
    private void saveToFile() {
        try {
            FileService.save(data);
        } catch (Exception e) {
            showError("Nie udało się zapisać danych");
        }
    }

    @FXML
    private void loadFromFile() {
        try {
            data.setAll(FileService.load());
        } catch (Exception e) {
            showError("Nie udało się wczytać danych");
        }
    }

    private void showError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR, msg);
        alert.showAndWait();
    }

    @FXML
    private void exitApp() {
        System.exit(0);
    }

    @FXML
    private TableView<PasswordEntry> tableView;

    @FXML
    private TableColumn<PasswordEntry, String> serviceColumn;

    @FXML
    private TableColumn<PasswordEntry, String> loginColumn;

    @FXML
    private TableColumn<PasswordEntry, String> passwordColumn;

    private final ObservableList<PasswordEntry> data =
            FXCollections.observableArrayList();

    private boolean showPasswords = false;

    @FXML
    private void initialize() {
        serviceColumn.setCellValueFactory(c -> c.getValue().serviceProperty());
        loginColumn.setCellValueFactory(c -> c.getValue().loginProperty());
        passwordColumn.setCellValueFactory(c -> c.getValue().passwordProperty());
        passwordColumn.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(showPasswords ? item : "******");
                }
            }
        });

        tableView.setItems(data);

        // Dane testowe
        data.add(new PasswordEntry("Google", "user1@gmail.com", "haslo1"));

        try {
            data.addAll(FileService.load());
        } catch (Exception e) {
            showError("Nie udało się wczytać danych");
        }

    }
}

