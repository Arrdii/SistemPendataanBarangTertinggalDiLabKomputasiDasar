package com.mycompany.sistempendataanbarangtertinggaldilabkomputasidasar.controller;

import com.mycompany.sistempendataanbarangtertinggaldilabkomputasidasar.util.DialogUtil;
import com.mycompany.sistempendataanbarangtertinggaldilabkomputasidasar.util.IndikatorValidasi;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyEvent;
import com.mycompany.sistempendataanbarangtertinggaldilabkomputasidasar.model.KoleksiBarangTidakDitemukanException;

/**
 * Controller tab Transaksi: memproses penanganan barang oleh petugas.
 */
public class TransaksiController extends ControllerTab {

    @FXML private TextField tfNomorBarang;
    @FXML private TextField tfNipPetugas;
    @FXML private TextArea taHasil;

    @Override
    public void segarkan() {
    }

    @FXML
    private void initialize() {
        tfNomorBarang.textProperty().addListener((obs, lama, baru) -> IndikatorValidasi.bersihkan(tfNomorBarang));
        tfNipPetugas.textProperty().addListener((obs, lama, baru) -> IndikatorValidasi.bersihkan(tfNipPetugas));
    }

    @FXML
    private void handleNomorTyped(KeyEvent event) {
        String karakter = event.getCharacter();
        if (!karakter.isEmpty() && !Character.isDigit(karakter.charAt(0))
                && !Character.isISOControl(karakter.charAt(0))) {
            event.consume();
        }
    }

    @FXML
    private void handlePilihBarang(ActionEvent event) {
        List<String> pilihan = FormatTeks.pilihanBarang(model);
        if (pilihan.isEmpty()) {
            DialogUtil.warning("Data Kosong", "Belum ada barang",
                    "Tambahkan barang terlebih dahulu pada tab Input Barang.");
            return;
        }
        Optional<String> hasil = DialogUtil.pilih("Pilih Barang", "Pilih barang yang akan ditangani",
                "Barang:", pilihan);
        hasil.ifPresent(this::isiNomorDariPilihan);
    }

    @FXML
    private void handleInputNip(ActionEvent event) {
        Optional<String> hasil = DialogUtil.inputTeks("Input NIP", "Masukkan NIP petugas",
                "NIP:", tfNipPetugas.getText());
        hasil.ifPresent(nip -> {
            tfNipPetugas.setText(nip.trim());
            konteks.tampilkanStatus("NIP diisi lewat dialog input.");
        });
    }

    @FXML
    private void handleProses(ActionEvent event) {
        String teksNomor = tfNomorBarang.getText().trim();
        String nip = tfNipPetugas.getText().trim();

        if (!kolomLengkap(teksNomor, nip)) {
            return;
        }
        if (!DialogUtil.setuju("Konfirmasi Transaksi", "Proses penanganan barang no. " + teksNomor + "?",
                "Status barang dapat berubah menjadi 'Sudah Dikembalikan'. Lanjutkan?")) {
            konteks.tampilkanStatus("Transaksi dibatalkan.");
            return;
        }
        jalankanTransaksi(teksNomor, nip);
    }

    private boolean kolomLengkap(String teksNomor, String nip) {
        if (!teksNomor.isEmpty() && !nip.isEmpty()) {
            return true;
        }
        if (teksNomor.isEmpty()) {
            IndikatorValidasi.tandai(tfNomorBarang);
        }
        if (nip.isEmpty()) {
            IndikatorValidasi.tandai(tfNipPetugas);
        }
        konteks.tampilkanStatus("Gagal: nomor barang dan NIP wajib diisi.");
        DialogUtil.warning("Validasi Gagal", "Data transaksi belum lengkap",
                "Nomor barang dan NIP petugas wajib diisi.");
        return false;
    }

    private void jalankanTransaksi(String teksNomor, String nip) {
        try {
            int nomor = Integer.parseInt(teksNomor);
            taHasil.setText(model.prosesTransaksi(nomor, nip));
            konteks.perbaruiSemua();
            konteks.tampilkanStatus("Transaksi penanganan barang no. " + nomor + " selesai.");
            DialogUtil.info("Transaksi Berhasil", "Penanganan barang selesai",
                    "Barang nomor " + nomor + " telah diproses. Lihat laporan pada kolom di bawah.");
        } catch (NumberFormatException e) {
            IndikatorValidasi.tandai(tfNomorBarang);
            konteks.tampilkanStatus("Error: " + PenangananError.tampilkan(e));
        } catch (KoleksiBarangTidakDitemukanException e) {
            konteks.tampilkanStatus("Error: " + PenangananError.tampilkan(e));
        } catch (IOException e) {
            konteks.perbaruiSemua();
            konteks.tampilkanStatus("Error: " + PenangananError.tampilkan(e));
        }
    }

    private void isiNomorDariPilihan(String pilihan) {
        try {
            int nomor = Integer.parseInt(pilihan.split(Konstanta.PEMISAH_PILIHAN)[0].trim());
            tfNomorBarang.setText(String.valueOf(nomor));
            konteks.tampilkanStatus("Barang nomor " + nomor + " dipilih dari dialog.");
        } catch (NumberFormatException e) {
            PenangananError.tampilkan(e);
        }
    }
}
