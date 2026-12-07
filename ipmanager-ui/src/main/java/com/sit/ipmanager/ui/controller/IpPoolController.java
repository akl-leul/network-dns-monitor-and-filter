package com.sit.ipmanager.ui.controller;

import com.sit.ipmanager.application.pool.IpPoolService;
import com.sit.ipmanager.ui.viewmodel.AllocationRow;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;

/** Controller for IP pool allocations and capacity monitoring. */
public class IpPoolController {

    private final IpPoolService ipPoolService;

    @FXML private Label subnetSummaryLabel;
    @FXML private TableView<AllocationRow> allocationsTable;

    public IpPoolController(IpPoolService ipPoolService) {
        this.ipPoolService = ipPoolService;
    }

    @FXML
    public void initialize() {
        refresh();
    }

    @FXML
    public void refresh() {
        subnetSummaryLabel.setText(ipPoolService.getSubnet() + " | Available: " + ipPoolService.getAvailableCount());
        allocationsTable.setItems(FXCollections.observableArrayList(
                ipPoolService.getAllocations().stream().map(AllocationRow::from).toList()));
    }
}
