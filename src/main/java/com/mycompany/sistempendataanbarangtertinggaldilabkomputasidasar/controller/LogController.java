package com.mycompany.sistempendataanbarangtertinggaldilabkomputasidasar.controller;

import java.io.IOException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.TextArea;

/**
 * Controller tab Log Aktivitas.
 */
public class LogController extends ControllerTab {

    @FXML private TextArea taLog;

    @Override
    public void segarkan() {
        try {
            taLog.setText(FormatTeks.log(model.bacaLogAktivitas()));
        } catch (IOException e) {
            taLog.setText("Gagal membaca log: " + e.getMessage());
        }
    }

    @FXML
    private void handleMuatLog(ActionEvent event) {
        segarkan();
        konteks.tampilkanStatus("Log aktivitas dimuat ulang.");
    }
}
