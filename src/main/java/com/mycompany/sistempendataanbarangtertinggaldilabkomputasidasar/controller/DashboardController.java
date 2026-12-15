package com.mycompany.sistempendataanbarangtertinggaldilabkomputasidasar.controller;

import com.mycompany.sistempendataanbarangtertinggaldilabkomputasidasar.model.DataContoh;
import com.mycompany.sistempendataanbarangtertinggaldilabkomputasidasar.model.DataTidakValidException;
import com.mycompany.sistempendataanbarangtertinggaldilabkomputasidasar.model.PengelolaPendataanBarang;
import com.mycompany.sistempendataanbarangtertinggaldilabkomputasidasar.util.DialogUtil;
import com.mycompany.sistempendataanbarangtertinggaldilabkomputasidasar.util.GayaTampilan;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

/**
 * Controller dashboard utama (Dashboard.fxml). Bertugas mengoordinasikan
 * controller tab melalui {@link KonteksDashboard}.
 */
public class DashboardController implements KonteksDashboard {

    @FXML private Label lblPetugasAktif;
    @FXML private Label lblStatistik;
    @FXML private Label lblStatus;
    @FXML private FormBarangController formBarangController;
    @FXML private DataBarangController dataBarangController;
    @FXML private PetugasController petugasController;
    @FXML private TransaksiController transaksiController;
    @FXML private LogController logController;

    private PengelolaPendataanBarang model;
    private Runnable aksiLogout;

    /**
     * Menyuntikkan Model ke dashboard dan seluruh controller tab (Dependency Injection).
     *
     * @param model objek Model bersama
     */
    public void setModel(PengelolaPendataanBarang model) {
        this.model = model;
        for (ControllerTab tab : daftarTab()) {
            tab.inisialisasi(model, this);
        }
        perbaruiSemua();
    }

    /**
     * @param username nama petugas yang sedang login
     */
    public void setPetugasAktif(String username) {
        lblPetugasAktif.setText("Petugas: " + username);
    }

    /**
     * @param aksi dipanggil setelah pengguna menyetujui logout
     */
    public void setOnLogout(Runnable aksi) {
        this.aksiLogout = aksi;
    }

    @Override
    public void perbaruiSemua() {
        for (ControllerTab tab : daftarTab()) {
            tab.segarkan();
        }
        lblStatistik.setText(FormatTeks.statistik(model));
    }

    @Override
    public void tampilkanStatus(String pesan) {
        lblStatus.setText(pesan);
    }

    @FXML
    private void handleSimpan(ActionEvent event) {
        try {
            model.simpanDataKeFile();
            tampilkanStatus("Data barang & petugas berhasil disimpan ke data_barang.dat.");
            DialogUtil.info("Penyimpanan Berhasil", "Data tersimpan",
                    "Data barang dan petugas disimpan ke data_barang.dat.");
        } catch (IOException e) {
            tampilkanStatus("Error: " + PenangananError.tampilkan(e));
        }
    }

    @FXML
    private void handleMuat(ActionEvent event) {
        if (!DialogUtil.setuju("Muat Data", "Muat ulang data dari file?",
                "Perubahan yang belum disimpan akan tertimpa data dari file.")) {
            return;
        }
        try {
            boolean ditemukan = model.muatDataDariFile();
            dataBarangController.bersihkanPencarian();
            perbaruiSemua();
            tampilkanStatus(ditemukan
                    ? "Data berhasil dimuat ulang dari data_barang.dat."
                    : "File data belum ditemukan. Data tidak diubah.");
        } catch (IOException | ClassNotFoundException e) {
            tampilkanStatus("Error: " + PenangananError.tampilkan(e));
        }
    }

    @FXML
    private void handleRefresh(ActionEvent event) {
        dataBarangController.bersihkanPencarian();
        perbaruiSemua();
        tampilkanStatus("Tampilan berhasil diperbarui.");
    }

    @FXML
    private void handleDataContoh(ActionEvent event) {
        try {
            int ditambah = DataContoh.isi(model);
            perbaruiSemua();
            tampilkanStatus(ditambah + " data contoh berhasil ditambahkan.");
            laporkanDataContoh(ditambah);
        } catch (DataTidakValidException | IOException e) {
            perbaruiSemua();
            tampilkanStatus("Error: " + PenangananError.tampilkan(e));
        }
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        if (!DialogUtil.setuju("Logout", "Keluar dari dashboard?", "Data akan disimpan otomatis sebelum logout.")) {
            return;
        }
        try {
            model.simpanDataKeFile();
            aksiLogout.run();
        } catch (IOException e) {
            tampilkanStatus("Error: " + PenangananError.tampilkan(e));
        }
    }

    private void laporkanDataContoh(int ditambah) {
        if (ditambah == 0) {
            DialogUtil.warning("Data Contoh", "Tidak ada data baru",
                    "Semua data contoh sudah ada (duplikat tidak ditambahkan).");
        } else {
            DialogUtil.info("Data Contoh", "Data contoh ditambahkan",
                    ditambah + " data contoh berhasil ditambahkan.");
        }
    }

    private List<ControllerTab> daftarTab() {
        return Arrays.asList(formBarangController, dataBarangController, petugasController,
                transaksiController, logController);
    }
}
