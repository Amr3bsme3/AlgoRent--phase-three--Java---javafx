package com.example.dashboard;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.Callback;

public class MainController {

    @FXML private TextField locationField;
    @FXML private TextField specializationField;
    @FXML private TableView<Job> jobTable;
    @FXML private TableColumn<Job, String> titleColumn;
    @FXML private TableColumn<Job, String> companyColumn;
    @FXML private TableColumn<Job, Void> actionColumn;

    @FXML
    public void initialize() {
        titleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));
        companyColumn.setCellValueFactory(new PropertyValueFactory<>("company"));
        addActionButtonToTable();
    }

    private void addActionButtonToTable() {
        Callback<TableColumn<Job, Void>, TableCell<Job, Void>> cellFactory = param -> new TableCell<>() {
            private final Button btn = new Button("تواصل");

            {
                btn.setOnAction(event -> {
                    Job job = getTableView().getItems().get(getIndex());
                    JobSearchHelper.openUrl(job.getUrl());
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(btn);
                }
            }
        };

        actionColumn.setCellFactory(cellFactory);
    }

    @FXML
    private void onSearchClicked() {
        String location = locationField.getText().trim();
        String specialization = specializationField.getText().trim();

        if (location.isEmpty() || specialization.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING, "من فضلك املأ الحقول");
            alert.show();
            return;
        }

        ObservableList<Job> jobs = FXCollections.observableArrayList(
                JobSearchHelper.searchJobs(specialization, location)
        );

        jobTable.setItems(jobs);
    }
}