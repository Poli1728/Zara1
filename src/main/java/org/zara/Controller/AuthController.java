package org.zara.Controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import org.zara.Model.*;
import org.zara.SceneHandler;

public class AuthController {

    @FXML private TabPane tabPane;

    @FXML private TextField loginUsername;
    @FXML private PasswordField loginPassword;
    @FXML private TextField loginPasswordVisible;
    @FXML private ImageView eyeIcon;
    @FXML private Button loginBtn;

    @FXML private TextField regFullName;
    @FXML private TextField regEmail;
    @FXML private TextField regUsername;
    @FXML private PasswordField regPassword;
    @FXML private Button registerBtn;

    @FXML private Label statusLabel;

    private boolean passwordVisible = false;

    private final Image eyeOpen =
            new Image(getClass().getResourceAsStream("/img/Occhio.png"));
    private final Image eyeClosed =
            new Image(getClass().getResourceAsStream("/img/Occhio_chiuso.png"));

    private final AuthService auth = new AuthService();

    @FXML
    public void initialize() {
        eyeIcon.setImage(eyeClosed);
    }

    @FXML
    private void togglePassword() {
        passwordVisible = !passwordVisible;

        if (passwordVisible) {
            loginPasswordVisible.setText(loginPassword.getText());
            loginPasswordVisible.setVisible(true);
            loginPasswordVisible.setManaged(true);

            loginPassword.setVisible(false);
            loginPassword.setManaged(false);

            eyeIcon.setImage(eyeOpen);
        } else {
            loginPassword.setText(loginPasswordVisible.getText());
            loginPassword.setVisible(true);
            loginPassword.setManaged(true);

            loginPasswordVisible.setVisible(false);
            loginPasswordVisible.setManaged(false);

            eyeIcon.setImage(eyeClosed);
        }
    }

    @FXML
    private void onLogin() {
        statusLabel.setText("");
        statusLabel.setStyle("-fx-text-fill:#b00020;");

        String u = loginUsername.getText();
        String p = passwordVisible
                ? loginPasswordVisible.getText()
                : loginPassword.getText();

        if (u.isBlank() || p.isBlank()) {
            statusLabel.setText("Inserisci username e password.");
            return;
        }

        try {
            User user = auth.login(u, p);
            if (user == null) {
                statusLabel.setText("Credenziali non valide.");
                return;
            }

            CurrentUser.set(user);
            SceneHandler.showRoot("/fxml/main.fxml");

        } catch (Exception ex) {
            statusLabel.setText("Errore durante il login.");
        }
    }

    @FXML
    private void onRegister() {
        statusLabel.setText("");
        statusLabel.setStyle("-fx-text-fill:#b00020;");

        FieldValidator.ValidationResult vu =
                FieldValidator.validate(FieldType.USERNAME, regUsername.getText());
        if (!vu.ok()) { statusLabel.setText(vu.message()); return; }

        FieldValidator.ValidationResult vp =
                FieldValidator.validate(FieldType.PASSWORD, regPassword.getText());
        if (!vp.ok()) { statusLabel.setText(vp.message()); return; }

        FieldValidator.ValidationResult vn =
                FieldValidator.validate(FieldType.FULL_NAME, regFullName.getText());
        if (!vn.ok()) { statusLabel.setText(vn.message()); return; }

        FieldValidator.ValidationResult ve =
                FieldValidator.validate(FieldType.EMAIL, regEmail.getText());
        if (!ve.ok()) { statusLabel.setText(ve.message()); return; }

        try {
            boolean ok = auth.register(
                    vu.value(),
                    vp.value(),
                    vn.value(),
                    ve.value()
            );

            if (!ok) {
                statusLabel.setText("Username già esistente.");
                return;
            }

            statusLabel.setStyle("-fx-text-fill:#1b5e20;");
            statusLabel.setText("Registrazione completata. Ora puoi accedere.");

            tabPane.getSelectionModel().select(0);
            loginUsername.setText(vu.value());
            loginPassword.clear();
            loginPasswordVisible.clear();

        } catch (Exception ex) {
            statusLabel.setText("Errore durante la registrazione.");
        }
    }
}
