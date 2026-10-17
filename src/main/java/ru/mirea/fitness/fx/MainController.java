package ru.mirea.fitness.fx;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;
import ru.mirea.fitness.exception.DataAccessException;
import ru.mirea.fitness.model.ApplicationStatus;
import ru.mirea.fitness.model.MembershipApplication;
import ru.mirea.fitness.repository.impl.ApplicationRepositoryJdbc;
import ru.mirea.fitness.repository.impl.ClientRepositoryJdbc;
import ru.mirea.fitness.service.ApplicationService;
import ru.mirea.fitness.service.ClientService;
import ru.mirea.fitness.service.StatisticsService;
import ru.mirea.fitness.util.ExcelExporter;

import java.io.File;
import java.util.Map;
import java.util.Optional;

public class MainController {

    @FXML private TableView<MembershipApplication> applicationTable;
    @FXML private TableColumn<MembershipApplication, Long> colId;
    @FXML private TableColumn<MembershipApplication, String> colClient;
    @FXML private TableColumn<MembershipApplication, String> colType;
    @FXML private TableColumn<MembershipApplication, String> colStatus;
    @FXML private TableColumn<MembershipApplication, String> colPrice;
    @FXML private TableColumn<MembershipApplication, String> colStartDate;
    @FXML private TableColumn<MembershipApplication, String> colComment;

    @FXML private TextField txtSearch;
    @FXML private ComboBox<ApplicationStatus> comboFilterStatus;
    @FXML private ComboBox<String> comboSort;

    private ApplicationService appService;
    private ClientService clientService;
    private StatisticsService statsService;
    private ObservableList<MembershipApplication> tableData;

    @FXML
    public void initialize() {
        var clientRepo = new ClientRepositoryJdbc();
        var appRepo = new ApplicationRepositoryJdbc();
        this.clientService = new ClientService(clientRepo);
        this.appService = new ApplicationService(appRepo, clientRepo);
        this.statsService = new StatisticsService(clientRepo, appRepo);

        // Настройка колонок
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colClient.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getClientName()));
        colType.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getType().getTitle()));
        colStatus.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getStatus().getTitle()));
        colPrice.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getPrice().toPlainString()));
        colStartDate.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getStartDate().toString()));
        colComment.setCellValueFactory(new PropertyValueFactory<>("comment"));

        // Настройка ComboBox
        comboFilterStatus.setItems(FXCollections.observableArrayList(ApplicationStatus.values()));
        comboFilterStatus.getItems().add(0, null);
        
        comboSort.setItems(FXCollections.observableArrayList(
                "По ID (возр.)", "По ID (убыв.)", "По цене (возр.)", "По цене (убыв.)",
                "По дате (возр.)", "По дате (убыв.)"
        ));

        loadData();
    }

    private void loadData() {
        try {
            tableData = FXCollections.observableArrayList(appService.findAll());
            applicationTable.setItems(tableData);
        } catch (DataAccessException e) {
            showAlert(Alert.AlertType.ERROR, "Ошибка БД", e.getMessage());
        }
    }

    @FXML
    private void handleRefresh() {
        loadData();
        txtSearch.clear();
        comboFilterStatus.getSelectionModel().clearSelection();
        comboSort.getSelectionModel().clearSelection();
    }

    @FXML
    private void handleSearch() {
        String query = txtSearch.getText().trim();
        if (query.isEmpty()) {
            loadData();
        } else {
            tableData.setAll(appService.searchByClientName(query));
        }
    }

    @FXML
    private void handleFilter() {
        ApplicationStatus status = comboFilterStatus.getValue();
        if (status == null) {
            loadData();
        } else {
            tableData.setAll(appService.filterByStatus(status));
        }
    }

    @FXML
    private void handleSort() {
        String sortType = comboSort.getValue();
        if (sortType == null) return;

        switch (sortType) {
            case "По ID (возр.)" -> tableData.setAll(appService.sortByCreatedAt(true));
            case "По ID (убыв.)" -> tableData.setAll(appService.sortByCreatedAt(false));
            case "По цене (возр.)" -> tableData.setAll(appService.sortByPrice(true));
            case "По цене (убыв.)" -> tableData.setAll(appService.sortByPrice(false));
            case "По дате (возр.)" -> tableData.setAll(appService.sortByCreatedAt(true));
            case "По дате (убыв.)" -> tableData.setAll(appService.sortByCreatedAt(false));
        }
    }

    @FXML
    private void handleAdd() {
        openDialog(null);
    }

    @FXML
    private void handleEdit() {
        MembershipApplication selected = applicationTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Внимание", "Выберите заявку для редактирования.");
            return;
        }
        openDialog(selected);
    }

    private void openDialog(MembershipApplication app) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/application_dialog.fxml"));
            DialogPane dialogPane = loader.load();
            
            ApplicationDialogController controller = loader.getController();
            controller.setApplication(app); // Передаем заявку (или null)

            Dialog<ButtonType> dialog = new Dialog<>();
            dialog.setDialogPane(dialogPane);
            dialog.setTitle(app == null ? "Новая заявка" : "Редактирование заявки");

            // Находим кнопку сохранения (OK) и добавляем фильтр
            ButtonType okButtonType = dialogPane.getButtonTypes().stream()
                    .filter(bt -> bt.getButtonData() == ButtonBar.ButtonData.OK_DONE)
                    .findFirst().orElse(null);

            if (okButtonType != null) {
                javafx.scene.control.Button okButton = (javafx.scene.control.Button) dialogPane.lookupButton(okButtonType);
                okButton.addEventFilter(javafx.event.ActionEvent.ACTION, event -> {
                    if (!controller.handleSave()) {
                        event.consume(); // Если валидация не прошла, не закрываем окно
                    }
                });
            }

            Optional<ButtonType> result = dialog.showAndWait();
            if (result.isPresent() && result.get().getButtonData() == ButtonBar.ButtonData.OK_DONE) {
                loadData(); // Обновляем таблицу после сохранения
            }
        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Ошибка", "Не удалось открыть окно: " + e.getMessage());
        }
    }

    @FXML
    private void handleDelete() {
        MembershipApplication selected = applicationTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Внимание", "Выберите заявку для удаления.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Подтверждение удаления");
        confirm.setHeaderText("Удалить заявку #" + selected.getId() + "?");
        confirm.setContentText("Это действие нельзя отменить.");

        if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            try {
                appService.delete(selected.getId());
                loadData();
            } catch (Exception e) {
                showAlert(Alert.AlertType.ERROR, "Ошибка", "Не удалось удалить: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleStats() {
        Map<String, String> stats = statsService.collect();
        StringBuilder sb = new StringBuilder();
        stats.forEach((k, v) -> sb.append(k).append(": ").append(v).append("\n"));
        showAlert(Alert.AlertType.INFORMATION, "Статистика", sb.toString());
    }

    @FXML
    private void handleExport() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Сохранить как...");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Excel Files", "*.xlsx")
        );
        fileChooser.setInitialFileName("applications.xlsx");
        
        File file = fileChooser.showSaveDialog(applicationTable.getScene().getWindow());
        if (file != null) {
            try {
                ExcelExporter.exportApplications(new java.util.ArrayList<>(tableData), file.getAbsolutePath());
                showAlert(Alert.AlertType.INFORMATION, "Успех", "Данные сохранены в " + file.getName());
            } catch (Exception e) {
                showAlert(Alert.AlertType.ERROR, "Ошибка экспорта", e.getMessage());
            }
        }
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}