package com.sit.ipmanager.ui.controller;

import com.sit.ipmanager.core.port.AlertRepository;
import com.sit.ipmanager.ui.viewmodel.AlertRow;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableView;

/** Controller for reviewing and acknowledging network anomaly alerts. */
public class AlertsController {

    private final AlertRepository alertRepository;

    @FXML private TableView<AlertRow> alertsTable;

    public AlertsController(AlertRepository alertRepository) {
        this.alertRepository = alertRepository;
    }

    @FXML
    public void initialize() {
        refresh();
    }

    @FXML
    public void acknowledgeSelected() {
        AlertRow selected = alertsTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            alertRepository.acknowledge(selected.id());
            refresh();
        }
    }

    @FXML
    public void refresh() {
        alertsTable.setItems(FXCollections.observableArrayList(
                alertRepository.findAll().stream().map(AlertRow::from).toList()));
    }
}
