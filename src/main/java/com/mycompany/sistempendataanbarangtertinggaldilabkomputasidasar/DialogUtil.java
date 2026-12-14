package com.mycompany.sistempendataanbarangtertinggaldilabkomputasidasar;

import java.util.List;
import java.util.Optional;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.TextInputDialog;

public class DialogUtil {

    public static final ButtonType YA = new ButtonType("Ya", ButtonData.OK_DONE);
    public static final ButtonType TIDAK = new ButtonType("Tidak", ButtonData.CANCEL_CLOSE);

    private DialogUtil() {
    }

    private static Alert buat(AlertType tipe, String judul, String header, String isi) {
        Alert alert = new Alert(tipe);
        alert.setTitle(judul);
        alert.setHeaderText(header);
        alert.setContentText(isi);
        return alert;
    }

    public static void info(String judul, String header, String isi) {
        buat(AlertType.INFORMATION, judul, header, isi).showAndWait();
    }

    public static void warning(String judul, String header, String isi) {
        buat(AlertType.WARNING, judul, header, isi).showAndWait();
    }

    public static void error(String judul, String header, String isi) {
        buat(AlertType.ERROR, judul, header, isi).showAndWait();
    }

    public static Optional<ButtonType> konfirmasi(String judul, String header, String isi) {
        Alert alert = buat(AlertType.CONFIRMATION, judul, header, isi);
        alert.getButtonTypes().setAll(YA, TIDAK);
        return alert.showAndWait();
    }

    public static Optional<String> inputTeks(String judul, String header,
            String label, String nilaiAwal) {
        TextInputDialog dialog = new TextInputDialog(nilaiAwal == null ? "" : nilaiAwal);
        dialog.setTitle(judul);
        dialog.setHeaderText(header);
        dialog.setContentText(label);
        return dialog.showAndWait();
    }

    public static Optional<String> pilih(String judul, String header,
            String label, List<String> pilihan) {
        ChoiceDialog<String> dialog = new ChoiceDialog<>(pilihan.get(0), pilihan);
        dialog.setTitle(judul);
        dialog.setHeaderText(header);
        dialog.setContentText(label);
        return dialog.showAndWait();
    }
}