package com.sit.ipmanager.ui.controller;

import com.sit.ipmanager.application.security.AdminAuthService;
import com.sit.ipmanager.core.model.AdminUser;
import com.sit.ipmanager.ui.navigation.Navigator;
import com.sit.ipmanager.ui.navigation.Screen;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import java.util.Optional;

/** Controller for the administrator login screen. */
public class LoginController {

    private final AdminAuthService authService;
    private final Navigator navigator;

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    public LoginController(AdminAuthService authService, Navigator navigator) {
        this.authService = authService;
        this.navigator = navigator;
    }

    @FXML
    public void handleLogin() {
        String username = usernameField.getText();
        char[] password = passwordField.getText().toCharArray();
        Optional<AdminUser> user = authService.authenticate(username, password);
        if (user.isPresent()) {
            navigator.showRoot(Screen.MAIN_LAYOUT);
        } else {
            errorLabel.setText("Invalid username or password");
        }
    }
}
