package com.sit.ipmanager.ui.controller;

import com.sit.ipmanager.application.security.AuditService;
import com.sit.ipmanager.core.port.SettingsRepository;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

/** Controller for application configuration settings. */
public class SettingsController {

    private final SettingsRepository settingsRepository;
    private final AuditService auditService;

    @FXML private TextField dnsPortField;
    @FXML private TextField upstreamDnsField;
    @FXML private Label statusLabel;

    public SettingsController(SettingsRepository settingsRepository, AuditService auditService) {
        this.settingsRepository = settingsRepository;
        this.auditService = auditService;
    }

    @FXML
    public void initialize() {
        dnsPortField.setText(settingsRepository.get("dns.port").orElse("5353"));
        upstreamDnsField.setText(settingsRepository.get("dns.upstream").orElse("8.8.8.8"));
    }

    @FXML
    public void saveSettings() {
        settingsRepository.set("dns.port", dnsPortField.getText().trim());
        settingsRepository.set("dns.upstream", upstreamDnsField.getText().trim());
        auditService.record("admin", "UPDATE_SETTINGS", "settings", "Updated DNS settings");
        statusLabel.setText("Settings saved.");
    }
}
