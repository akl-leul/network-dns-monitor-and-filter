package com.sit.ipmanager.ui.controller;

import com.sit.ipmanager.application.report.ReportService;
import com.sit.ipmanager.core.model.ReportFormat;
import com.sit.ipmanager.core.model.Subnet;
import com.sit.ipmanager.core.report.Report;
import com.sit.ipmanager.infrastructure.report.ReportFactory;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import java.io.IOException;
import java.nio.file.Path;

/** Controller for generating and exporting CSV/PDF network reports. */
public class ReportsController {

    private final ReportService reportService;
    private final Subnet defaultSubnet;

    @FXML private ComboBox<ReportFormat> formatCombo;
    @FXML private TextField outputPathField;
    @FXML private Label statusLabel;

    public ReportsController(ReportService reportService, Subnet defaultSubnet) {
        this.reportService = reportService;
        this.defaultSubnet = defaultSubnet;
    }

    @FXML
    public void initialize() {
        formatCombo.setItems(FXCollections.observableArrayList(ReportFormat.values()));
        formatCombo.getSelectionModel().select(ReportFormat.CSV);
        outputPathField.setText("reports/network-report.csv");
    }

    @FXML
    public void exportReport() {
        ReportFormat format = formatCombo.getValue();
        Path destination = Path.of(outputPathField.getText().trim());
        Report report = reportService.buildNetworkAndDnsReport(defaultSubnet);
        try {
            ReportFactory.create(format).export(report, destination);
            statusLabel.setText("Exported " + format + " report to " + destination);
        } catch (IOException ex) {
            statusLabel.setText("Export failed: " + ex.getMessage());
        }
    }
}
