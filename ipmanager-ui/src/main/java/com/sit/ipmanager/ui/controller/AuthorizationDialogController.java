package com.sit.ipmanager.ui.controller;

import com.sit.ipmanager.application.security.ConsentService;
import com.sit.ipmanager.core.model.MacAddress;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

/** Controller for recording device monitoring consent and authorization. */
public class AuthorizationDialogController {

    private final ConsentService consentService;

    @FXML private TextField macField;
    @FXML private TextField notesField;
    @FXML private CheckBox consentCheck;
    @FXML private Label statusLabel;

    public AuthorizationDialogController(ConsentService consentService) {
        this.consentService = consentService;
    }

    @FXML
    public void saveConsent() {
        try {
            MacAddress mac = MacAddress.parse(macField.getText().trim());
            consentService.recordConsent(mac, consentCheck.isSelected(), "admin", notesField.getText());
            statusLabel.setText("Consent saved for " + mac);
        } catch (RuntimeException ex) {
            statusLabel.setText("Error: " + ex.getMessage());
        }
    }
}
