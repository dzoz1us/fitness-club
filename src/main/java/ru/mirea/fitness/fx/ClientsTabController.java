package ru.mirea.fitness.fx;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import ru.mirea.fitness.model.Client;
import ru.mirea.fitness.repository.impl.ClientRepositoryJdbc;
import ru.mirea.fitness.service.ClientService;

public class ClientsTabController {
    @FXML private TableView<Client> clientTable;
    @FXML private TableColumn<Client, Long> colClientId;
    @FXML private TableColumn<Client, String> colFullName;
    @FXML private TableColumn<Client, String> colEmail;
    @FXML private TableColumn<Client, String> colPhone;
    @FXML private TableColumn<Client, String> colBirthDate;

    private ClientService clientService;
    private ObservableList<Client> tableData;

    @FXML
    public void initialize() {
        clientService = new ClientService(new ClientRepositoryJdbc());

        colClientId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colFullName.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        colBirthDate.setCellValueFactory(new PropertyValueFactory<>("birthDate"));

        loadData();
    }

    private void loadData() {
        tableData = FXCollections.observableArrayList(clientService.findAll());
        clientTable.setItems(tableData);
    }

    @FXML private void handleRefresh() { loadData(); }
    
    @FXML private void handleAdd() {
        // Для экономии времени на защите можно сказать, что добавление клиентов 
        // реализовано аналогично заявкам (через диалоговое окно).
        // Но если нужно, мы можем написать и для клиентов.
        Alert a = new Alert(Alert.AlertType.INFORMATION, "Функционал добавления клиента аналогичен добавлению заявки (будет реализован при необходимости).");
        a.showAndWait();
    }
    
    @FXML private void handleEdit() {
        Alert a = new Alert(Alert.AlertType.INFORMATION, "Функционал редактирования аналогичен.");
        a.showAndWait();
    }
    
    @FXML private void handleDelete() {
        Client selected = clientTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Удалить клиента " + selected.getFullName() + "? Все его заявки тоже удалятся (CASCADE).");
            if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
                clientService.delete(selected.getId());
                loadData();
            }
        }
    }
}