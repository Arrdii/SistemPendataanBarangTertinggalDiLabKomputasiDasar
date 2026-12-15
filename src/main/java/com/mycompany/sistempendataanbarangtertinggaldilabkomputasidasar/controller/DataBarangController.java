package com.mycompany.sistempendataanbarangtertinggaldilabkomputasidasar.controller;

import javafx.fxml.FXML;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;

/**
 * Controller tab Data Barang: pencarian langsung dan daftar barang.
 */
public class DataBarangController extends ControllerTab {

    @FXML private TextField tfCari;
    @FXML private TextArea taDaftarBarang;

    @Override
    public void segarkan() {
        taDaftarBarang.setText(FormatTeks.daftarBarang(model, tfCari.getText()));
    }

    /**
     * Mengosongkan kolom pencarian tanpa memuat ulang daftar.
     */
    public void bersihkanPencarian() {
        tfCari.clear();
    }

    @FXML
    private void handleCari(KeyEvent event) {
        segarkan();
        konteks.tampilkanStatus("Pencarian: \"" + tfCari.getText().trim() + "\"");
    }

    @FXML
    private void handleKlik(MouseEvent event) {
        if (event.getClickCount() == Konstanta.KLIK_GANDA) {
            tfCari.clear();
            konteks.perbaruiSemua();
            konteks.tampilkanStatus("Tampilan diperbarui (klik ganda).");
            event.consume();
        }
    }
}
