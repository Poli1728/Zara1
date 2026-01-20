package org.zara.Controller;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import org.zara.Model.ImageBase64Codec;
import org.zara.Model.ProductDAO;

import java.io.File;
import java.util.Locale;

public class ProdottiController {


    @FXML private TextField txtId;
    @FXML private TextField txtName;
    @FXML private TextField txtPrice;
    @FXML private Spinner<Integer> spnStock;
    @FXML private TextArea txtDescription;

    @FXML private TextField txtNewCategory;

    @FXML private ImageView imgPreview;
    @FXML private Label lblStatus;
    @FXML private Button btnDelete;


    @FXML private TableView<ProductRow> tblProducts;
    @FXML private TableColumn<ProductRow, Number> colId;
    @FXML private TableColumn<ProductRow, String> colName;
    @FXML private TableColumn<ProductRow, String> colPrice;
    @FXML private TableColumn<ProductRow, Number> colStock;
    @FXML private TableColumn<ProductRow, String> colCategories;


    private final FileChooser fileChooser = new FileChooser();
    private String currentImageB64 = null;

    private final ObservableList<String> categories = FXCollections.observableArrayList();
    private final ObservableList<ProductRow> productRows = FXCollections.observableArrayList();

    private final ProductDAO dao = new ProductDAO();

    @FXML
    public void initialize() {
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Immagini", "*.png", "*.jpg", "*.jpeg", "*.webp")
        );

        spnStock.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 1_000_000, 0));
        btnDelete.setDisable(true);

        setupTable();
        reloadAll();
    }


    private void setupTable() {
        tblProducts.setItems(productRows);

        colId.setCellValueFactory(c -> c.getValue().idProperty());
        colName.setCellValueFactory(c -> c.getValue().nameProperty());
        colPrice.setCellValueFactory(c -> c.getValue().priceTextProperty());
        colStock.setCellValueFactory(c -> c.getValue().stockProperty());
        colCategories.setCellValueFactory(c -> c.getValue().categoryProperty());

        tblProducts.getSelectionModel().selectedItemProperty().addListener((obs, oldV, row) -> {
            if (row != null) loadRowIntoForm(row);
        });
    }

    private void reloadAll() {
        productRows.setAll(dao.findAllProductsSimple().stream().map(ProductRow::from).toList());

        clearSelectionAndForm();
        setStatusOk("Prodotti caricati.");
    }



    @FXML
    private void onUploadImage() {
        File f = fileChooser.showOpenDialog(null);
        if (f == null) return;

        currentImageB64 = ImageBase64Codec.fileToDataUrl(f.getPath());
        imgPreview.setImage(ImageBase64Codec.dataUrlToImage(currentImageB64));
        setStatusOk("Immagine caricata.");
    }

    @FXML
    private void onClearImage() {
        currentImageB64 = null;
        imgPreview.setImage(null);
        setStatusOk("Immagine rimossa.");
    }

    @FXML
    private void onSave() {
        String name = safe(txtName.getText());
        String desc = safe(txtDescription.getText());
        String priceText = safe(txtPrice.getText()).replace(",", ".");
        int stock = spnStock.getValue();

        if (name.isBlank()) { setStatusErr("Nome obbligatorio."); return; }
        if (desc.isBlank()) { setStatusErr("Descrizione obbligatoria."); return; }
        if (priceText.isBlank()) { setStatusErr("Prezzo obbligatorio."); return; }

        double price;
        try {
            price = Double.parseDouble(priceText);
        } catch (NumberFormatException ex) {
            setStatusErr("Prezzo non valido.");
            return;
        }

        String category = txtNewCategory.getText();
        if (category == null || category.isBlank()) {
            setStatusErr("Seleziona una categoria.");
            return;
        }

        Integer id = parseNullableInt(txtId.getText());

        if (id == null) {
            int newId = dao.insertProduct(name, desc, price, currentImageB64, stock, category);
            setStatusOk("Prodotto inserito (ID " + newId + ").");
        } else {
            dao.updateProduct(id, name, desc, price, currentImageB64, stock, category);
            setStatusOk("Prodotto aggiornato (ID " + id + ").");
        }

        reloadAll();
    }

    @FXML
    private void onDelete() {
        Integer id = parseNullableInt(txtId.getText());
        if (id == null) {
            setStatusErr("Seleziona un prodotto da eliminare.");
            return;
        }
        dao.deleteProduct(id);
        setStatusOk("Prodotto eliminato (ID " + id + ").");
        reloadAll();
    }

    @FXML
    private void onClearForm() {
        clearSelectionAndForm();
        setStatusOk("Form pulito.");
    }


    private void loadRowIntoForm(ProductRow row) {
        txtId.setText(String.valueOf(row.id));
        txtName.setText(row.name);
        txtDescription.setText(row.description);
        txtPrice.setText(String.valueOf(row.price));
        spnStock.getValueFactory().setValue(row.stock);

        currentImageB64 = row.imageB64;
        imgPreview.setImage(ImageBase64Codec.dataUrlToImage(currentImageB64));

        txtNewCategory.setText(row.category);

        btnDelete.setDisable(false);
        setStatusOk("Selezionato prodotto ID " + row.id + " (modifica e premi Salva).");
    }

    private void clearSelectionAndForm() {
        tblProducts.getSelectionModel().clearSelection();
        txtId.clear();
        txtName.clear();
        txtDescription.clear();
        txtPrice.clear();
        spnStock.getValueFactory().setValue(0);

        txtNewCategory.clear();

        currentImageB64 = null;
        imgPreview.setImage(null);

        btnDelete.setDisable(true);
    }


    private void setStatusErr(String msg) {
        lblStatus.setStyle("-fx-text-fill: #b00020;");
        lblStatus.setText(msg);
    }

    private void setStatusOk(String msg) {
        lblStatus.setStyle("-fx-text-fill: #1b5e20;");
        lblStatus.setText(msg);
    }

    private static String safe(String s) {
        return s == null ? "" : s.trim();
    }

    private static Integer parseNullableInt(String s) {
        try {
            String t = safe(s);
            if (t.isBlank()) return null;
            return Integer.parseInt(t);
        } catch (Exception e) {
            return null;
        }
    }


    public static class ProductRow {
        private final int id;
        private final String name;
        private final String description;
        private final double price;
        private final int stock;
        private final String imageB64;
        private final String category;

        public ProductRow(int id, String name, String description, double price, int stock,
                          String imageB64, String category) {
            this.id = id;
            this.name = name;
            this.description = description;
            this.price = price;
            this.stock = stock;
            this.imageB64 = imageB64;
            this.category = category;
        }

        public static ProductRow from(ProductDAO.ProductSimple p) {
            return new ProductRow(
                    p.id(), p.name(), p.description(), p.price(), p.stock(), p.imageB64(), p.category()
            );
        }

        public SimpleIntegerProperty idProperty() { return new SimpleIntegerProperty(id); }
        public SimpleStringProperty nameProperty() { return new SimpleStringProperty(name); }
        public SimpleStringProperty priceTextProperty() { return new SimpleStringProperty(String.format(Locale.US, "%.2f", price)); }
        public SimpleIntegerProperty stockProperty() { return new SimpleIntegerProperty(stock); }
        public SimpleStringProperty categoryProperty() { return new SimpleStringProperty(category == null ? "" : category); }
    }
}