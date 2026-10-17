package ru.mirea.fitness.fx;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.util.StringConverter;
import ru.mirea.fitness.exception.BusinessException;
import ru.mirea.fitness.model.*;
import ru.mirea.fitness.repository.impl.ApplicationRepositoryJdbc;
import ru.mirea.fitness.repository.impl.ClientRepositoryJdbc;
import ru.mirea.fitness.service.ApplicationService;
import ru.mirea.fitness.service.ClientService;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ApplicationDialogController {

    @FXML private ComboBox<Client> comboClient;
    @FXML private ComboBox<MembershipType> comboType;
    @FXML private ComboBox<ApplicationStatus> comboStatus;
    @FXML private TextField txtPrice;
    @FXML private DatePicker datePickerStart;
    @FXML private TextArea txtComment;

    private ApplicationService appService;
    private ClientService clientService;
    private MembershipApplication currentApp;

    @FXML
    public void initialize() {
        var clientRepo = new ClientRepositoryJdbc();
        var appRepo = new ApplicationRepositoryJdbc();
        this.clientService = new ClientService(clientRepo);
        this.appService = new ApplicationService(appRepo, clientRepo);

        // Загружаем клиентов в ComboBox
        comboClient.setItems(FXCollections.observableArrayList(clientService.findAll()));
        // Настраиваем отображение клиента в выпадающем списке (только ФИО)
        comboClient.setConverter(new StringConverter<>() {
            @Override public String toString(Client c) { return c == null ? "" : c.getFullName(); }
            @Override public Client fromString(String s) { return null; }
        });

        comboType.setItems(FXCollections.observableArrayList(MembershipType.values()));
        comboStatus.setItems(FXCollections.observableArrayList(ApplicationStatus.values()));
    }

    // Передаем данные, если это редактирование
    public void setApplication(MembershipApplication app) {
        this.currentApp = app;
        if (app != null) {
            // Находим клиента по ID для выбора в ComboBox
            clientService.tryGet(app.getClientId()).ifPresent(c -> comboClient.setValue(c));
            comboType.setValue(app.getType());
            comboStatus.setValue(app.getStatus());
            txtPrice.setText(app.getPrice().toPlainString());
            datePickerStart.setValue(app.getStartDate());
            txtComment.setText(app.getComment());
        } else {
            comboStatus.setValue(ApplicationStatus.NEW);
            comboStatus.setDisable(true); // Новую заявку всегда создаем со статусом NEW
            datePickerStart.setValue(LocalDate.now());
        }
    }

    // Валидация и сохранение (возвращает true при успехе, false при ошибке)
    public boolean handleSave() {
        try {
            Client client = comboClient.getValue();
            if (client == null) throw new BusinessException("Выберите клиента");
            
            MembershipType type = comboType.getValue();
            if (type == null) throw new BusinessException("Выберите тип абонемента");

            BigDecimal price;
            try {
                price = new BigDecimal(txtPrice.getText().replace(',', '.'));
            } catch (NumberFormatException e) {
                throw new BusinessException("Некорректная цена");
            }

            LocalDate startDate = datePickerStart.getValue();
            String comment = txtComment.getText();

            if (currentApp == null) {
                // Создание
                appService.create(client.getId(), type, price, startDate, comment);
            } else {
                // Редактирование
                appService.update(currentApp.getId(), type, price, startDate, comment);
                // Если статус изменился вручную через ComboBox
                if (comboStatus.getValue() != currentApp.getStatus()) {
                    appService.changeStatus(currentApp.getId(), comboStatus.getValue());
                }
            }
            
            return true; // Успех

        } catch (BusinessException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Ошибка");
            alert.setHeaderText("Проверьте введенные данные");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
            return false; // Ошибка валидации (не закрываем окно)
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}