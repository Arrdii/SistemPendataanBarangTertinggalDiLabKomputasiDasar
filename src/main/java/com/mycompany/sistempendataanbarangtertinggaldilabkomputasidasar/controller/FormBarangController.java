package com.mycompany.sistempendataanbarangtertinggaldilabkomputasidasar.controller;

import com.mycompany.sistempendataanbarangtertinggaldilabkomputasidasar.model.BarangDokumen;
import com.mycompany.sistempendataanbarangtertinggaldilabkomputasidasar.model.BarangElektronik;
import com.mycompany.sistempendataanbarangtertinggaldilabkomputasidasar.model.BarangNonElektronik;
import com.mycompany.sistempendataanbarangtertinggaldilabkomputasidasar.model.BarangTertinggal;
import com.mycompany.sistempendataanbarangtertinggaldilabkomputasidasar.model.DataTidakValidException;
import com.mycompany.sistempendataanbarangtertinggaldilabkomputasidasar.util.DialogUtil;
import com.mycompany.sistempendataanbarangtertinggaldilabkomputasidasar.util.GayaTampilan;
import com.mycompany.sistempendataanbarangtertinggaldilabkomputasidasar.util.IndikatorValidasi;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.util.StringConverter;

/**
 * Controller form input barang (FormBarang.fxml). Aturan validasi domain
 * didelegasikan ke Model; controller hanya menampilkan indikatornya.
 */
public class FormBarangController extends ControllerTab {

    @FXML private Label lblJudulForm;
    @FXML private ComboBox<String> cbJenis;
    @FXML private DatePicker dpTanggal;
    @FXML private TextField tfNama;
    @FXML private TextField tfLokasi;
    @FXML private TextField tfKhusus1;
    @FXML private TextField tfKhusus2;
    @FXML private Label lblKhusus1;
    @FXML private Label lblKhusus2;
    @FXML private Label lblErrTanggal;
    @FXML private Label lblErrNama;
    @FXML private Label lblErrLokasi;
    @FXML private Label lblErrKhusus1;
    @FXML private Label lblErrKhusus2;
    @FXML private Label lblErrKonfirmasi;
    @FXML private Label lblHitungCatatan;
    @FXML private Label lblStatusForm;
    @FXML private ToggleGroup tgPrioritas;
    @FXML private RadioButton rbRendah;
    @FXML private RadioButton rbSedang;
    @FXML private RadioButton rbTinggi;
    @FXML private TextArea taCatatan;
    @FXML private CheckBox cbKonfirmasi;
    @FXML private Button btnTambah;
    @FXML private Button btnReset;

    @Override
    public void segarkan() {
    }

    @FXML
    private void initialize() {
        cbJenis.getItems().addAll(Konstanta.JENIS_ELEKTRONIK, Konstanta.JENIS_NON_ELEKTRONIK,
                Konstanta.JENIS_DOKUMEN);
        cbJenis.setValue(Konstanta.JENIS_ELEKTRONIK);
        perbaruiLabelKhusus();
        aturDatePicker();
        aturCatatan();
        tgPrioritas.selectToggle(rbSedang);
        pasangPendengarJenis();
        pasangValidasiLangsung();
    }

    @FXML
    private void handleTambah(ActionEvent event) {
        Object sumber = event.getSource();
        if (sumber instanceof Button) {
            setStatus("ActionEvent dari tombol \"" + ((Button) sumber).getText() + "\" diterima.",
                    GayaTampilan.STATUS_INFO);
        }
        simpanBarang();
    }

    @FXML
    private void handleReset(ActionEvent event) {
        Object sumber = event.getSource();
        String nama = (sumber instanceof Button) ? ((Button) sumber).getText() : "?";
        resetForm();
        setStatus("Form direset melalui tombol \"" + nama + "\".", GayaTampilan.STATUS_INFO);
    }

    @FXML
    private void handlePrioritas(ActionEvent event) {
        Object sumber = event.getSource();
        if (sumber instanceof RadioButton) {
            setStatus("Prioritas dipilih: " + ((RadioButton) sumber).getText(), GayaTampilan.STATUS_INFO);
        }
    }

    @FXML
    private void handleKeyPressed(KeyEvent event) {
        KeyCode kode = event.getCode();
        if (kode == KeyCode.ENTER) {
            pindahKeKolomBerikutnya(event.getSource());
            event.consume();
        } else if (kode == KeyCode.ESCAPE) {
            resetForm();
            setStatus("Tombol [ESC] ditekan: form direset.", GayaTampilan.STATUS_INFO);
            event.consume();
        }
    }

    @FXML
    private void handleKlikJudul(MouseEvent event) {
        if (event.getClickCount() == Konstanta.KLIK_GANDA) {
            isiContoh();
            setStatus("Klik ganda terdeteksi: contoh data diisikan.", GayaTampilan.STATUS_OK);
            event.consume();
        }
    }

    private void simpanBarang() {
        try {
            if (!validasiSemua()) {
                fokusKeErrorPertama();
                setStatus("Gagal: ada isian yang belum valid, periksa tanda merah.", GayaTampilan.STATUS_ERROR);
                DialogUtil.warning("Validasi Gagal", "Data belum dapat disimpan",
                        "Terdapat isian yang tidak valid. Perbaiki kolom bertanda merah lalu coba lagi.");
                return;
            }
            BarangTertinggal barang = buatBarang();
            if (!DialogUtil.setuju("Konfirmasi Simpan", "Simpan barang \"" + barang.getNamaBarang() + "\"?",
                    ringkasan(barang))) {
                setStatus("Penyimpanan dibatalkan oleh pengguna.", GayaTampilan.STATUS_INFO);
                return;
            }
            model.tambahBarang(barang);
            selesaiSimpan(barang);
        } catch (DataTidakValidException | IOException | RuntimeException e) {
            setStatus("Error: " + PenangananError.tampilkan(e), GayaTampilan.STATUS_ERROR);
        } finally {
            konteks.perbaruiSemua();
        }
    }

    private void selesaiSimpan(BarangTertinggal barang) {
        resetForm();
        String pesan = "Sukses: barang \"" + barang.getNamaBarang() + "\" berhasil ditambahkan.";
        setStatus(pesan, GayaTampilan.STATUS_OK);
        konteks.tampilkanStatus(pesan);
        DialogUtil.info("Berhasil", "Data tersimpan",
                "Barang \"" + barang.getNamaBarang() + "\" berhasil ditambahkan ke daftar.");
    }

    private BarangTertinggal buatBarang() throws DataTidakValidException {
        String jenis = cbJenis.getValue();
        String nama = tfNama.getText();
        String lokasi = tfLokasi.getText();
        String tanggal = BarangTertinggal.formatTanggal(dpTanggal.getValue());
        String k1 = tfKhusus1.getText();
        String k2 = tfKhusus2.getText();
        int status = BarangTertinggal.BELUM_DIKLAIM;

        BarangTertinggal barang;
        if (jenis == null) {
            throw new DataTidakValidException("Jenis", "Jenis barang belum dipilih.");
        }
        switch (jenis) {
            case Konstanta.JENIS_ELEKTRONIK:
                barang = new BarangElektronik(nama, lokasi, tanggal, status, k1, k2);
                break;
            case Konstanta.JENIS_NON_ELEKTRONIK:
                barang = new BarangNonElektronik(nama, lokasi, tanggal, status, k1, k2);
                break;
            case Konstanta.JENIS_DOKUMEN:
                barang = new BarangDokumen(nama, lokasi, tanggal, status, k1, k2);
                break;
            default:
                throw new DataTidakValidException("Jenis", "Jenis barang \"" + jenis + "\" tidak dikenal.");
        }
        barang.setPrioritas(teksPrioritas());
        barang.setCatatan(taCatatan.getText());
        return barang;
    }

    private boolean validasiSemua() {
        boolean valid = true;
        valid &= validasiTeks(tfNama, lblErrNama, BarangTertinggal.FIELD_NAMA,
                BarangTertinggal.NAMA_MIN, BarangTertinggal.NAMA_MAKS);
        valid &= validasiTeks(tfLokasi, lblErrLokasi, BarangTertinggal.FIELD_LOKASI,
                BarangTertinggal.LOKASI_MIN, BarangTertinggal.LOKASI_MAKS);
        valid &= validasiTanggal();
        valid &= validasiTeks(tfKhusus1, lblErrKhusus1, namaKolom(lblKhusus1),
                BarangTertinggal.ATRIBUT_MIN, BarangTertinggal.ATRIBUT_MAKS);
        valid &= validasiTeks(tfKhusus2, lblErrKhusus2, namaKolom(lblKhusus2),
                BarangTertinggal.ATRIBUT_MIN, BarangTertinggal.ATRIBUT_MAKS);
        valid &= validasiKonfirmasi();
        return valid && validasiDuplikat();
    }

    private boolean validasiTeks(TextField kolom, Label labelError, String namaField, int min, int maks) {
        try {
            BarangTertinggal.validasiTeks(kolom.getText(), namaField, min, maks);
            IndikatorValidasi.bersih(kolom, labelError);
            return true;
        } catch (DataTidakValidException e) {
            return IndikatorValidasi.error(kolom, labelError, e.getMessage());
        }
    }

    private boolean validasiTanggal() {
        LocalDate tanggal = dpTanggal.getValue();
        try {
            BarangTertinggal.validasiTanggal(tanggal == null ? null : BarangTertinggal.formatTanggal(tanggal));
            IndikatorValidasi.bersih(null, lblErrTanggal);
            return true;
        } catch (DataTidakValidException e) {
            return IndikatorValidasi.error(null, lblErrTanggal, e.getMessage());
        }
    }

    private boolean validasiKonfirmasi() {
        if (!cbKonfirmasi.isSelected()) {
            return IndikatorValidasi.error(null, lblErrKonfirmasi, "Centang pernyataan ini sebelum menyimpan.");
        }
        IndikatorValidasi.bersih(null, lblErrKonfirmasi);
        return true;
    }

    private boolean validasiDuplikat() {
        String tanggal = BarangTertinggal.formatTanggal(dpTanggal.getValue());
        if (model.isBarangDuplikat(tfNama.getText(), tfLokasi.getText(), tanggal)) {
            return IndikatorValidasi.error(tfNama, lblErrNama,
                    "Barang dengan nama, lokasi, dan tanggal yang sama sudah tercatat (duplikat).");
        }
        return true;
    }

    private void fokusKeErrorPertama() {
        if (lblErrNama.isVisible()) {
            tfNama.requestFocus();
        } else if (lblErrLokasi.isVisible()) {
            tfLokasi.requestFocus();
        } else if (lblErrKhusus1.isVisible()) {
            tfKhusus1.requestFocus();
        } else if (lblErrKhusus2.isVisible()) {
            tfKhusus2.requestFocus();
        }
    }

    private void aturDatePicker() {
        dpTanggal.setValue(BarangTertinggal.tanggalTerbaru());
        dpTanggal.setEditable(false);
        dpTanggal.setConverter(new StringConverter<LocalDate>() {
            @Override
            public String toString(LocalDate tanggal) {
                return tanggal == null ? "" : BarangTertinggal.formatTanggal(tanggal);
            }

            @Override
            public LocalDate fromString(String teks) {
                try {
                    return (teks == null || teks.isEmpty()) ? null
                            : LocalDate.parse(teks, java.time.format.DateTimeFormatter.ofPattern(BarangTertinggal.FORMAT_TANGGAL));
                } catch (DateTimeParseException e) {
                    return null;
                }
            }
        });
        dpTanggal.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate item, boolean kosong) {
                super.updateItem(item, kosong);
                boolean diluarRentang = item != null && (item.isAfter(BarangTertinggal.tanggalTerbaru())
                        || item.isBefore(BarangTertinggal.tanggalTerlama()));
                if (!kosong && diluarRentang) {
                    setDisable(true);
                    setStyle("-fx-background-color: #f1f5f9;");
                }
            }
        });
    }

    private void aturCatatan() {
        taCatatan.setTextFormatter(new TextFormatter<String>(perubahan ->
                perubahan.getControlNewText().length() <= BarangTertinggal.CATATAN_MAKS ? perubahan : null));
        taCatatan.textProperty().addListener((obs, lama, baru) ->
                lblHitungCatatan.setText(baru.length() + "/" + BarangTertinggal.CATATAN_MAKS));
    }

    private void pasangPendengarJenis() {
        cbJenis.valueProperty().addListener((obs, lama, baru) -> {
            perbaruiLabelKhusus();
            tfKhusus1.clear();
            tfKhusus2.clear();
            IndikatorValidasi.bersih(tfKhusus1, lblErrKhusus1);
            IndikatorValidasi.bersih(tfKhusus2, lblErrKhusus2);
        });
    }

    private void pasangValidasiLangsung() {
        tfNama.focusedProperty().addListener((obs, dulu, sekarang) -> {
            if (!sekarang && !tfNama.getText().isEmpty()) {
                validasiTeks(tfNama, lblErrNama, BarangTertinggal.FIELD_NAMA,
                        BarangTertinggal.NAMA_MIN, BarangTertinggal.NAMA_MAKS);
            }
        });
        tfLokasi.focusedProperty().addListener((obs, dulu, sekarang) -> {
            if (!sekarang && !tfLokasi.getText().isEmpty()) {
                validasiTeks(tfLokasi, lblErrLokasi, BarangTertinggal.FIELD_LOKASI,
                        BarangTertinggal.LOKASI_MIN, BarangTertinggal.LOKASI_MAKS);
            }
        });
        tfNama.textProperty().addListener((obs, lama, baru) -> IndikatorValidasi.bersih(tfNama, lblErrNama));
        tfLokasi.textProperty().addListener((obs, lama, baru) -> IndikatorValidasi.bersih(tfLokasi, lblErrLokasi));
        tfKhusus1.textProperty().addListener((obs, lama, baru) -> IndikatorValidasi.bersih(tfKhusus1, lblErrKhusus1));
        tfKhusus2.textProperty().addListener((obs, lama, baru) -> IndikatorValidasi.bersih(tfKhusus2, lblErrKhusus2));
        dpTanggal.valueProperty().addListener((obs, lama, baru) -> IndikatorValidasi.bersih(null, lblErrTanggal));
        cbKonfirmasi.selectedProperty().addListener((obs, lama, baru) -> {
            if (baru) {
                IndikatorValidasi.bersih(null, lblErrKonfirmasi);
            }
        });
    }

    private void pindahKeKolomBerikutnya(Object sumber) {
        Node[] urutan = {cbJenis, dpTanggal, tfNama, tfLokasi, tfKhusus1, tfKhusus2, taCatatan};
        for (int i = 0; i < urutan.length - 1; i++) {
            if (urutan[i] == sumber) {
                urutan[i + 1].requestFocus();
                return;
            }
        }
    }

    private void isiContoh() {
        cbJenis.setValue(Konstanta.JENIS_ELEKTRONIK);
        tfNama.setText(Konstanta.CONTOH_NAMA);
        tfLokasi.setText(Konstanta.CONTOH_LOKASI);
        dpTanggal.setValue(BarangTertinggal.tanggalTerbaru());
        tfKhusus1.setText(Konstanta.CONTOH_KHUSUS_1);
        tfKhusus2.setText(Konstanta.CONTOH_KHUSUS_2);
        taCatatan.setText(Konstanta.CONTOH_CATATAN);
    }

    private String ringkasan(BarangTertinggal barang) {
        return "Jenis      : " + cbJenis.getValue()
                + "\nLokasi     : " + barang.getLokasiDitemukan()
                + "\nTanggal    : " + barang.getTanggalDitemukan()
                + "\nPrioritas  : " + barang.getPrioritas();
    }

    private String teksPrioritas() {
        Toggle terpilih = tgPrioritas.getSelectedToggle();
        if (terpilih instanceof RadioButton) {
            return ((RadioButton) terpilih).getText();
        }
        return BarangTertinggal.PRIORITAS_SEDANG;
    }

    private String namaKolom(Label label) {
        return label.getText().replace(":", "");
    }

    private void perbaruiLabelKhusus() {
        String jenis = cbJenis.getValue();
        if (Konstanta.JENIS_NON_ELEKTRONIK.equals(jenis)) {
            aturKolomKhusus("Warna:", "Contoh: Hitam", "Jenis Barang:", "Contoh: Botol minum");
        } else if (Konstanta.JENIS_DOKUMEN.equals(jenis)) {
            aturKolomKhusus("Jenis Dokumen:", "Contoh: KTM", "Nama Pemilik:", "Contoh: Andi Saputra");
        } else {
            aturKolomKhusus("Merek:", "Contoh: Kingston", "Kondisi:", "Contoh: Baik");
        }
    }

    private void aturKolomKhusus(String label1, String contoh1, String label2, String contoh2) {
        lblKhusus1.setText(label1);
        tfKhusus1.setPromptText(contoh1);
        lblKhusus2.setText(label2);
        tfKhusus2.setPromptText(contoh2);
    }

    private void resetForm() {
        cbJenis.setValue(Konstanta.JENIS_ELEKTRONIK);
        tfNama.clear();
        tfLokasi.clear();
        tfKhusus1.clear();
        tfKhusus2.clear();
        taCatatan.clear();
        dpTanggal.setValue(BarangTertinggal.tanggalTerbaru());
        tgPrioritas.selectToggle(rbSedang);
        cbKonfirmasi.setSelected(false);
        IndikatorValidasi.bersih(tfNama, lblErrNama);
        IndikatorValidasi.bersih(tfLokasi, lblErrLokasi);
        IndikatorValidasi.bersih(tfKhusus1, lblErrKhusus1);
        IndikatorValidasi.bersih(tfKhusus2, lblErrKhusus2);
        IndikatorValidasi.bersih(null, lblErrTanggal);
        IndikatorValidasi.bersih(null, lblErrKonfirmasi);
    }

    private void setStatus(String pesan, String gaya) {
        lblStatusForm.setText(pesan);
        lblStatusForm.setStyle(gaya);
    }
}
