package com.mycompany.sistempendataanbarangtertinggaldilabkomputasidasar.controller;

import com.mycompany.sistempendataanbarangtertinggaldilabkomputasidasar.model.DataTidakValidException;
import com.mycompany.sistempendataanbarangtertinggaldilabkomputasidasar.model.Petugas;
import com.mycompany.sistempendataanbarangtertinggaldilabkomputasidasar.util.DialogUtil;
import com.mycompany.sistempendataanbarangtertinggaldilabkomputasidasar.util.IndikatorValidasi;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

/**
 * Controller tab Petugas: menambah dan menampilkan petugas.
 */
public class PetugasController extends ControllerTab {

    @FXML private TextField tfNip;
    @FXML private TextField tfNama;
    @FXML private Label lblError;
    @FXML private TextArea taDaftarPetugas;

    @Override
    public void segarkan() {
        taDaftarPetugas.setText(FormatTeks.daftarPetugas(model));
    }

    @FXML
    private void initialize() {
        tfNip.textProperty().addListener((obs, lama, baru) -> IndikatorValidasi.bersihkan(tfNip));
        tfNama.textProperty().addListener((obs, lama, baru) -> IndikatorValidasi.bersihkan(tfNama));
    }

    @FXML
    private void handleTambah(ActionEvent event) {
        List<String> galat = validasiKolom();
        if (!galat.isEmpty()) {
            lblError.setText(String.join("\n", galat));
            konteks.tampilkanStatus("Gagal: data petugas tidak valid.");
            DialogUtil.warning("Validasi Gagal", "Data petugas belum valid", String.join("\n", galat));
            return;
        }
        try {
            Petugas petugas = new Petugas(tfNip.getText(), tfNama.getText());
            model.tambahPetugas(petugas);
            selesaiTambah(petugas);
        } catch (DataTidakValidException e) {
            tandaiKolomBermasalah(e);
            konteks.tampilkanStatus("Error: " + PenangananError.tampilkan(e));
        } catch (IOException e) {
            konteks.perbaruiSemua();
            konteks.tampilkanStatus("Error: " + PenangananError.tampilkan(e));
        }
    }

    private List<String> validasiKolom() {
        List<String> galat = new ArrayList<>();
        lblError.setText("");
        try {
            Petugas.validasiNip(tfNip.getText());
        } catch (DataTidakValidException e) {
            IndikatorValidasi.tandai(tfNip);
            galat.add(e.getMessage());
        }
        try {
            Petugas.validasiNama(tfNama.getText());
        } catch (DataTidakValidException e) {
            IndikatorValidasi.tandai(tfNama);
            galat.add(e.getMessage());
        }
        return galat;
    }

    private void tandaiKolomBermasalah(DataTidakValidException e) {
        lblError.setText(e.getMessage());
        if (Petugas.FIELD_NIP.equals(e.getNamaField())) {
            IndikatorValidasi.tandai(tfNip);
        }
    }

    private void selesaiTambah(Petugas petugas) {
        tfNip.clear();
        tfNama.clear();
        lblError.setText("");
        konteks.perbaruiSemua();
        konteks.tampilkanStatus("Sukses: Petugas \"" + petugas.getNama() + "\" berhasil ditambahkan.");
        DialogUtil.info("Berhasil", "Petugas ditambahkan",
                "Petugas \"" + petugas.getNama() + "\" (NIP " + petugas.getNip() + ") berhasil disimpan.");
    }
}
