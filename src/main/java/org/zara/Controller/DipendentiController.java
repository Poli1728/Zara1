package org.zara.Controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import org.zara.Model.Employee;
import org.zara.Model.EmployeeDAO;
import org.zara.Model.ImageBase64Codec;

import java.io.File;
import java.net.URL;

public class DipendentiController {

    @FXML private FlowPane cardsContainer;

    @FXML private TextField txtName;
    @FXML private TextField txtRole;
    @FXML private TextField txtSalary;
    @FXML private TextField txtPhotoUrl;

    @FXML private ImageView previewImage;
    @FXML private Label statusLabel;

    private final EmployeeDAO employeeDAO = new EmployeeDAO();
    private final ObservableList<Employee> employees = FXCollections.observableArrayList();

    private final FileChooser fileChooser = new FileChooser();
    private Employee selectedEmployee = null;

    @FXML
    private void initialize() {
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Immagini", "*.png", "*.jpg", "*.jpeg")
        );

        employees.setAll(employeeDAO.findAll());
        refreshCards();
        setStatus("Pagina dipendenti caricata dal database.");
    }


    private void refreshCards() {
        cardsContainer.getChildren().clear();

        for (Employee e : employees) {
            VBox card = createEmployeeCard(e);
            cardsContainer.getChildren().add(card);
        }
    }

    private VBox createEmployeeCard(Employee e) {
        VBox card = new VBox(5);
        card.setStyle(
                "-fx-background-color: white;" +
                        "-fx-padding: 10;" +
                        "-fx-border-color: #dcdcdc;" +
                        "-fx-border-radius: 6;" +
                        "-fx-background-radius: 6;" +
                        "-fx-effect: dropshadow(one-pass-box, rgba(0,0,0,0.1), 4, 0, 0, 2);"
        );
        card.setPrefWidth(200);

        ImageView img = new ImageView();
        img.setFitWidth(120);
        img.setFitHeight(120);
        img.setPreserveRatio(true);

        if (e.getPhoto() != null && !e.getPhoto().isBlank()) {
            img.setImage(loadImage(e.getPhoto()));
        }

        Label nameLbl = new Label(e.getName());
        nameLbl.setStyle("-fx-font-weight: bold; -fx-font-size: 14;");

        Label roleLbl = new Label(e.getRole());
        roleLbl.setStyle("-fx-text-fill: #555555;");

        Label salaryLbl = new Label(String.format("Salario: %.2f €", e.getSalary()));
        salaryLbl.setStyle("-fx-text-fill: #2c3e50;");

        card.getChildren().addAll(img, nameLbl, roleLbl, salaryLbl);

        card.setOnMouseClicked(ev -> selectEmployee(e));

        return card;
    }

    private void selectEmployee(Employee e) {
        selectedEmployee = e;
        txtName.setText(e.getName());
        txtRole.setText(e.getRole());
        txtSalary.setText(String.valueOf(e.getSalary()));
        txtPhotoUrl.setText(e.getPhoto());
        updatePreviewImage(e.getPhoto());
        setStatus("Selezionato: " + e.getName());
    }

    private void updatePreviewImage(String path) {
        if (path == null || path.isBlank()) {
            previewImage.setImage(null);
            return;
        }
        previewImage.setImage(loadImage(path));
    }

    private Image loadImage(String path) {
        try {
            if (path == null || path.isBlank()) {
                return null;
            }

            if (path.startsWith("file:")) {
                return new Image(path, true);
            } else {
                File f = new File(path);
                if (f.exists()) {
                    return new Image(f.toURI().toString(), true);
                }
            }

            return ImageBase64Codec.dataUrlToImage(path);

        } catch (Exception ignored) {
        }

        return null;
    }

    private void setStatus(String msg) {
        if (statusLabel != null) {
            statusLabel.setText(msg);
        }
    }


    @FXML
    private void onUploadPhoto() {
        File file = fileChooser.showOpenDialog(null);
        if (file != null) {
            String dataUrl = org.zara.Model.ImageBase64Codec.fileToDataUrl(String.valueOf(file));
            txtPhotoUrl.setText(dataUrl);
            updatePreviewImage(dataUrl);
            setStatus("Foto caricata.");
        }
    }

    @FXML
    private void onAddOrUpdate() {
        String name = txtName.getText().trim();
        String role = txtRole.getText().trim();
        String salaryText = txtSalary.getText().trim();
        String photoPath = txtPhotoUrl.getText().trim();

        if (name.isEmpty() || role.isEmpty() || salaryText.isEmpty()) {
            setStatus("Compila nome, ruolo e salario.");
            return;
        }

        double salary;
        try {
            salary = Double.parseDouble(salaryText.replace(",", "."));
        } catch (NumberFormatException ex) {
            setStatus("Salario non valido.");
            return;
        }

        if (selectedEmployee != null) {
            selectedEmployee.setName(name);
            selectedEmployee.setRole(role);
            selectedEmployee.setSalary(salary);
            selectedEmployee.setPhoto(photoPath);

            boolean ok = employeeDAO.update(selectedEmployee);
            if (ok) {
                setStatus("Dipendente aggiornato nel database.");
            } else {
                setStatus("Errore nell'aggiornamento del dipendente.");
            }

        } else {

            Employee e = new Employee(name, role, salary, photoPath);


            Employee inserted = employeeDAO.insert(e);
            if (inserted != null) {
                employees.add(inserted);
                setStatus("Dipendente aggiunto al database.");
            } else {
                setStatus("Errore nell'inserimento del dipendente.");
            }
        }

        refreshCards();
        updatePreviewImage(photoPath);
    }

    @FXML
    private void onRemove() {
        if (selectedEmployee == null) {
            setStatus("Seleziona prima un dipendente da rimuovere (clic su una card).");
            return;
        }

        boolean ok = employeeDAO.delete(selectedEmployee);
        if (ok) {
            employees.remove(selectedEmployee);
            selectedEmployee = null;
            onClear();
            refreshCards();
            setStatus("Dipendente rimosso dal database.");
        } else {
            setStatus("Errore nella rimozione del dipendente.");
        }
    }

    @FXML
    private void onClear() {
        txtName.clear();
        txtRole.clear();
        txtSalary.clear();
        txtPhotoUrl.clear();
        previewImage.setImage(null);
        selectedEmployee = null;
        setStatus("Campi puliti.");
    }
}