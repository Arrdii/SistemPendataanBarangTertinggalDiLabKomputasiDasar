package com.mycompany.sistempendataanbarangtertinggaldilabkomputasidasar.controller;

import com.mycompany.sistempendataanbarangtertinggaldilabkomputasidasar.model.Autentikasi;
import com.mycompany.sistempendataanbarangtertinggaldilabkomputasidasar.util.DialogUtil;
import com.mycompany.sistempendataanbarangtertinggaldilabkomputasidasar.util.GayaTampilan;
import com.mycompany.sistempendataanbarangtertinggaldilabkomputasidasar.util.IndikatorValidasi;
import java.util.function.Consumer;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

/**
 * Controller halaman login (Login.fxml).
 */
public class LoginController {

    private static final String INFO_AWAL = "Tips: Tekan Enter untuk masuk, atau ESC untuk reset form.";

    @FXML private TextField tfUsername;
    @FXML private PasswordField pfPassword;
    @FXML private Label lblInfo;

    private Consumer<String> aksiLoginBerhasil;

    /**
     * @param aksi dipanggil dengan username setelah login berhasil
     */
    public void setOnLoginBerhasil(Consumer<String> aksi) {
        this.aksiLoginBerhasil = aksi;
    }

    @FXML
    private void initialize() {
        lblInfo.setText(INFO_AWAL);
        tfUsername.textProperty().addListener((obs, lama, baru) -> IndikatorValidasi.bersihkan(tfUsername));
        pfPassword.textProperty().addListener((obs, lama, baru) -> IndikatorValidasi.bersihkan(pfPassword));
    }

    @FXML
    private void handleUsernameEnter(ActionEvent event) {
        pfPassword.requestFocus();
    }

    @FXML
    private void handleLogin(ActionEvent event) {
        String username = tfUsername.getText().trim();
        String password = pfPassword.getText();

        if (username.isEmpty() || password.isEmpty()) {
            tolakKolomKosong(username, password);
        } else if (Autentikasi.verifikasi(username, password)) {
            lblInfo.setText("Login berhasil. Memuat dashboard...");
            lblInfo.setStyle(GayaTampilan.STATUS_OK);
            aksiLoginBerhasil.accept(username);
        } else {
            tolakKredensial();
        }
    }

    @FXML
    private void handleReset(ActionEvent event) {
        resetForm();
    }

    @FXML
    private void handleKeyPressed(KeyEvent event) {
        if (event.getCode() == KeyCode.ESCAPE) {
            resetForm();
            event.consume();
        }
    }

    private void tolakKolomKosong(String username, String password) {
        if (username.isEmpty()) {
            IndikatorValidasi.tandai(tfUsername);
        }
        if (password.isEmpty()) {
            IndikatorValidasi.tandai(pfPassword);
        }
        lblInfo.setText("Username dan password tidak boleh kosong!");
        lblInfo.setStyle(GayaTampilan.STATUS_ERROR);
        DialogUtil.warning("Validasi Login", "Data login belum lengkap", "Username dan password wajib diisi.");
    }

    private void tolakKredensial() {
        pfPassword.clear();
        IndikatorValidasi.tandai(tfUsername);
        IndikatorValidasi.tandai(pfPassword);
        lblInfo.setText("Login gagal! Gunakan username 'admin' dan password 'admin123'.");
        lblInfo.setStyle(GayaTampilan.STATUS_ERROR);
        DialogUtil.error("Login Gagal", "Username atau password salah", "Silakan periksa kembali data login Anda.");
    }

    private void resetForm() {
        tfUsername.clear();
        pfPassword.clear();
        IndikatorValidasi.bersihkan(tfUsername);
        IndikatorValidasi.bersihkan(pfPassword);
        lblInfo.setText(INFO_AWAL);
        lblInfo.setStyle(GayaTampilan.STATUS_INFO);
        tfUsername.requestFocus();
    }
}
