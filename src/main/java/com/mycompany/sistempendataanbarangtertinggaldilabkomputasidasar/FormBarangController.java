package com.mycompany.sistempendataanbarangtertinggaldilabkomputasidasar;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.regex.Pattern;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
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

public class FormBarangController {

    private static final String JENIS_ELEKTRONIK = "Elektronik";
    private static final String JENIS_NON_ELEKTRONIK = "Non-Elektronik";
    private static final String JENIS_DOKUMEN = "Dokumen";

    private static final Pattern POLA_TEKS = Pattern.compile("^[\\p{L}0-9 .,\\-/()']+$");
    private static final DateTimeFormatter FORMAT_TANGGAL = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private static final String STYLE_FIELD_ERROR = "-fx-border-color: #dc2626; -fx-border-width: 1.5; -fx-border-radius: 3;";
    private static final String STYLE_FIELD_OK = "";
    private static final String STYLE_STATUS_OK = "-fx-font-size: 11px; -fx-text-fill: #0284c7;";
    private static final String STYLE_STATUS_ERROR = "-fx-font-size: 11px; -fx-text-fill: #dc2626;";
    private static final String STYLE_STATUS_INFO = "-fx-font-size: 11px; -fx-text-fill: #334155;";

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

    private PengelolaPendataanBarang pengelola;
    private Runnable aksiSetelahDataBerubah;
    private Consumer<String> aksiStatus;

    @FXML
    private void initialize() {
        cbJenis.getItems().addAll(JENIS_ELEKTRONIK, JENIS_NON_ELEKTRONIK, JENIS_DOKUMEN);
        cbJenis.setValue(JENIS_ELEKTRONIK);
        perbaruiLabelKhusus();

        dpTanggal.setValue(LocalDate.now());
        dpTanggal.setEditable(false);

        dpTanggal.setConverter(new StringConverter<LocalDate>() {
            @Override
            public String toString(LocalDate tanggal) {
                return tanggal == null ? "" : tanggal.format(FORMAT_TANGGAL);
            }

            @Override
            public LocalDate fromString(String teks) {
                try {
                    return (teks == null || teks.isEmpty()) ? null : LocalDate.parse(teks, FORMAT_TANGGAL);
                } catch (java.time.format.DateTimeParseException e) {
                    return null;
                }
            }
        });

        dpTanggal.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate item, boolean kosong) {
                super.updateItem(item, kosong);
                if (!kosong && item != null && item.isAfter(LocalDate.now())) {
                    setDisable(true);
                    setStyle("-fx-background-color: #f1f5f9;");
                }
            }
        });

        tgPrioritas.selectToggle(rbSedang);

        taCatatan.setTextFormatter(new TextFormatter<String>(
                perubahan -> perubahan.getControlNewText().length() <= 200 ? perubahan : null));
        taCatatan.textProperty().addListener((obs, lama, baru) ->
                lblHitungCatatan.setText(baru.length() + "/200"));

        cbJenis.valueProperty().addListener((obs, lama, baru) -> {
            perbaruiLabelKhusus();
            tfKhusus1.clear();
            tfKhusus2.clear();
            hapusError(tfKhusus1, lblErrKhusus1);
            hapusError(tfKhusus2, lblErrKhusus2);
        });

        tfNama.focusedProperty().addListener((obs, dulu, sekarang) -> {
            if (!sekarang && !tfNama.getText().isEmpty()) {
                validasiTeks(tfNama, lblErrNama, "Nama barang", 3, 50);
            }
        });
        tfLokasi.focusedProperty().addListener((obs, dulu, sekarang) -> {
            if (!sekarang && !tfLokasi.getText().isEmpty()) {
                validasiTeks(tfLokasi, lblErrLokasi, "Lokasi", 3, 60);
            }
        });

        tfNama.textProperty().addListener((obs, lama, baru) -> hapusError(tfNama, lblErrNama));
        tfLokasi.textProperty().addListener((obs, lama, baru) -> hapusError(tfLokasi, lblErrLokasi));
        tfKhusus1.textProperty().addListener((obs, lama, baru) -> hapusError(tfKhusus1, lblErrKhusus1));
        tfKhusus2.textProperty().addListener((obs, lama, baru) -> hapusError(tfKhusus2, lblErrKhusus2));
        dpTanggal.valueProperty().addListener((obs, lama, baru) -> hapusError(null, lblErrTanggal));
        cbKonfirmasi.selectedProperty().addListener((obs, lama, baru) -> {
            if (baru) {
                hapusError(null, lblErrKonfirmasi);
            }
        });
    }

    public void setPengelola(PengelolaPendataanBarang pengelola,
            Runnable aksiSetelahDataBerubah, Consumer<String> aksiStatus) {
        this.pengelola = pengelola;
        this.aksiSetelahDataBerubah = aksiSetelahDataBerubah;
        this.aksiStatus = aksiStatus;
    }

    @FXML
    private void handleTambah(ActionEvent event) {
        Object sumber = event.getSource();
        if (sumber instanceof Button) {
            setStatus("ActionEvent dari tombol \"" + ((Button) sumber).getText() + "\" diterima.",
                    STYLE_STATUS_INFO);
        }
        simpanBarang();
    }

    @FXML
    private void handleReset(ActionEvent event) {
        Object sumber = event.getSource();
        String nama = (sumber instanceof Button) ? ((Button) sumber).getText() : "?";
        resetForm();
        setStatus("Form direset melalui tombol \"" + nama + "\".", STYLE_STATUS_INFO);
    }

    @FXML
    private void handlePrioritas(ActionEvent event) {
        Object sumber = event.getSource();
        if (sumber instanceof RadioButton) {
            setStatus("Prioritas dipilih: " + ((RadioButton) sumber).getText(), STYLE_STATUS_INFO);
        }
    }

    @FXML
    private void handleKeyPressed(KeyEvent event) {
        KeyCode kode = event.getCode();
        Object sumber = event.getSource();

        if (kode == KeyCode.ENTER) {
            Node[] urutan = {cbJenis, dpTanggal, tfNama, tfLokasi, tfKhusus1, tfKhusus2, taCatatan};
            for (int i = 0; i < urutan.length - 1; i++) {
                if (urutan[i] == sumber) {
                    urutan[i + 1].requestFocus();
                    break;
                }
            }
            event.consume();
        } else if (kode == KeyCode.ESCAPE) {
            resetForm();
            setStatus("Tombol [ESC] ditekan: form direset.", STYLE_STATUS_INFO);
            event.consume();
        }
    }

    @FXML
    private void handleKlikJudul(MouseEvent event) {
        if (event.getClickCount() == 2) {
            cbJenis.setValue(JENIS_ELEKTRONIK);
            tfNama.setText("Flashdisk Sandisk");
            tfLokasi.setText("Lab 1, meja 4");
            dpTanggal.setValue(LocalDate.now());
            tfKhusus1.setText("Sandisk");
            tfKhusus2.setText("Baik");
            taCatatan.setText("Ditemukan di dekat komputer nomor 4.");
            setStatus("Klik ganda terdeteksi: contoh data diisikan.", STYLE_STATUS_OK);
            event.consume();
        }
    }

    private boolean validasiTeks(TextField tf, Label lblErr, String namaField, int min, int max) {
        String isi = (tf.getText() == null) ? "" : tf.getText().trim();

        if (isi.isEmpty()) {
            return tampilkanError(tf, lblErr, namaField + " tidak boleh kosong.");
        }
        if (isi.length() < min || isi.length() > max) {
            return tampilkanError(tf, lblErr,
                    namaField + " harus " + min + "-" + max + " karakter (sekarang " + isi.length() + ").");
        }
        if (!POLA_TEKS.matcher(isi).matches()) {
            return tampilkanError(tf, lblErr,
                    namaField + " hanya boleh huruf, angka, spasi, dan tanda . , - / ( )");
        }
        hapusError(tf, lblErr);
        return true;
    }

    private boolean validasiTanggal() {
        LocalDate tanggal = dpTanggal.getValue();
        LocalDate hariIni = LocalDate.now();

        if (tanggal == null) {
            return tampilkanError(null, lblErrTanggal, "Tanggal wajib dipilih.");
        }
        if (tanggal.isAfter(hariIni)) {
            return tampilkanError(null, lblErrTanggal, "Tanggal tidak boleh di masa depan.");
        }
        if (tanggal.isBefore(hariIni.minusYears(1))) {
            return tampilkanError(null, lblErrTanggal, "Tanggal tidak boleh lebih dari 1 tahun yang lalu.");
        }
        hapusError(null, lblErrTanggal);
        return true;
    }

    private boolean validasiKonfirmasi() {
        if (!cbKonfirmasi.isSelected()) {
            return tampilkanError(null, lblErrKonfirmasi, "Centang pernyataan ini sebelum menyimpan.");
        }
        hapusError(null, lblErrKonfirmasi);
        return true;
    }

    private boolean validasiDuplikat() {
        if (pengelola == null || dpTanggal.getValue() == null) {
            return true;
        }
        String tanggal = dpTanggal.getValue().format(FORMAT_TANGGAL);
        if (pengelola.isBarangDuplikat(tfNama.getText().trim(), tfLokasi.getText().trim(), tanggal)) {
            return tampilkanError(tfNama, lblErrNama,
                    "Barang dengan nama, lokasi, dan tanggal yang sama sudah tercatat (duplikat).");
        }
        return true;
    }

    private boolean validasiSemua() {
        boolean valid = true;

        valid &= validasiTeks(tfNama, lblErrNama, "Nama barang", 3, 50);
        valid &= validasiTeks(tfLokasi, lblErrLokasi, "Lokasi", 3, 60);
        valid &= validasiTanggal();
        valid &= validasiTeks(tfKhusus1, lblErrKhusus1, lblKhusus1.getText().replace(":", ""), 2, 40);
        valid &= validasiTeks(tfKhusus2, lblErrKhusus2, lblKhusus2.getText().replace(":", ""), 2, 40);
        valid &= validasiKonfirmasi();
        if (valid) {
            valid = validasiDuplikat();
        }
        return valid;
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

    private void simpanBarang() {
        try {
            if (pengelola == null) {
                throw new IllegalStateException("Pengelola data belum dihubungkan ke form.");
            }

            if (!validasiSemua()) {
                fokusKeErrorPertama();
                setStatus("Gagal: ada isian yang belum valid, periksa tanda merah.", STYLE_STATUS_ERROR);
                DialogUtil.warning("Validasi Gagal", "Data belum dapat disimpan",
                        "Terdapat isian yang tidak valid. Perbaiki kolom bertanda merah lalu coba lagi.");
                return;
            }

            if (pengelola.getJumlahBarang() >= pengelola.getKapasitasRuang()) {
                throw new DataTidakValidException("kapasitas",
                        "Ruang penyimpanan penuh (kapasitas " + pengelola.getKapasitasRuang() + " barang).");
            }

            BarangTertinggal barang = buatBarang();

            Optional<ButtonType> jawaban = DialogUtil.konfirmasi(
                    "Konfirmasi Simpan",
                    "Simpan barang \"" + tfNama.getText().trim() + "\"?",
                    "Jenis      : " + cbJenis.getValue()
                    + "\nLokasi     : " + tfLokasi.getText().trim()
                    + "\nTanggal    : " + dpTanggal.getValue().format(FORMAT_TANGGAL)
                    + "\nPrioritas  : " + teksPrioritas());

            if (jawaban.isPresent() && DialogUtil.YA.equals(jawaban.get())) {
                String namaBarang = barang.getNamaBarang();
                pengelola.tambahBarang(barang);
                resetForm();
                setStatus("Sukses: barang \"" + namaBarang + "\" berhasil ditambahkan.", STYLE_STATUS_OK);
                if (aksiSetelahDataBerubah != null) {
                    aksiSetelahDataBerubah.run();
                }
                if (aksiStatus != null) {
                    aksiStatus.accept("Sukses: barang \"" + namaBarang + "\" berhasil ditambahkan.");
                }
                DialogUtil.info("Berhasil", "Data tersimpan",
                        "Barang \"" + namaBarang + "\" berhasil ditambahkan ke daftar.");
            } else {
                setStatus("Penyimpanan dibatalkan oleh pengguna.", STYLE_STATUS_INFO);
            }

        } catch (DataTidakValidException e) {
            setStatus("Error: " + e.getMessage(), STYLE_STATUS_ERROR);
            DialogUtil.error("Data Tidak Valid", "Kolom: " + e.getNamaField(), e.getMessage());
        } catch (NullPointerException e) {
            setStatus("Error: ada komponen/data yang kosong (null).", STYLE_STATUS_ERROR);
            DialogUtil.error("Kesalahan Data", "Ada data yang bernilai kosong (null)",
                    "Pastikan semua kolom terisi lalu coba lagi.");
        } catch (RuntimeException e) {
            setStatus("Error tak terduga: " + e.getMessage(), STYLE_STATUS_ERROR);
            DialogUtil.error("Kesalahan Tak Terduga", "Aplikasi tetap berjalan",
                    String.valueOf(e.getMessage()));
        }
    }

    private BarangTertinggal buatBarang() throws DataTidakValidException {
        String jenis = cbJenis.getValue();
        if (jenis == null) {
            throw new DataTidakValidException("jenis", "Jenis barang belum dipilih.");
        }

        String nama = tfNama.getText().trim();
        String lokasi = tfLokasi.getText().trim();
        String tanggal = dpTanggal.getValue().format(FORMAT_TANGGAL);
        String k1 = tfKhusus1.getText().trim();
        String k2 = tfKhusus2.getText().trim();

        BarangTertinggal barang;
        if (JENIS_ELEKTRONIK.equals(jenis)) {
            barang = new BarangElektronik(nama, lokasi, tanggal, 1, k1, k2);
        } else if (JENIS_NON_ELEKTRONIK.equals(jenis)) {
            barang = new BarangNonElektronik(nama, lokasi, tanggal, 1, k1, k2);
        } else if (JENIS_DOKUMEN.equals(jenis)) {
            barang = new BarangDokumen(nama, lokasi, tanggal, 1, k1, k2);
        } else {
            throw new DataTidakValidException("jenis", "Jenis barang \"" + jenis + "\" tidak dikenal.");
        }

        barang.setPrioritas(teksPrioritas());
        String catatan = taCatatan.getText() == null ? "" : taCatatan.getText().trim();
        barang.setCatatan(catatan);
        return barang;
    }

    private String teksPrioritas() {
        Toggle terpilih = tgPrioritas.getSelectedToggle();
        if (terpilih instanceof RadioButton) {
            return ((RadioButton) terpilih).getText();
        }
        return "Sedang";
    }

    private void perbaruiLabelKhusus() {
        String jenis = cbJenis.getValue();
        if (JENIS_NON_ELEKTRONIK.equals(jenis)) {
            lblKhusus1.setText("Warna:");
            tfKhusus1.setPromptText("Contoh: Hitam");
            lblKhusus2.setText("Jenis Barang:");
            tfKhusus2.setPromptText("Contoh: Botol minum");
        } else if (JENIS_DOKUMEN.equals(jenis)) {
            lblKhusus1.setText("Jenis Dokumen:");
            tfKhusus1.setPromptText("Contoh: KTM");
            lblKhusus2.setText("Nama Pemilik:");
            tfKhusus2.setPromptText("Contoh: Andi Saputra");
        } else {
            lblKhusus1.setText("Merek:");
            tfKhusus1.setPromptText("Contoh: Kingston");
            lblKhusus2.setText("Kondisi:");
            tfKhusus2.setPromptText("Contoh: Baik");
        }
    }

    private boolean tampilkanError(TextField tf, Label lblErr, String pesan) {
        if (tf != null) {
            tf.setStyle(STYLE_FIELD_ERROR);
        }
        lblErr.setText(pesan);
        lblErr.setVisible(true);
        lblErr.setManaged(true);
        return false;
    }

    private void hapusError(TextField tf, Label lblErr) {
        if (tf != null) {
            tf.setStyle(STYLE_FIELD_OK);
        }
        lblErr.setText("");
        lblErr.setVisible(false);
        lblErr.setManaged(false);
    }

    private void resetForm() {
        cbJenis.setValue(JENIS_ELEKTRONIK);
        tfNama.clear();
        tfLokasi.clear();
        tfKhusus1.clear();
        tfKhusus2.clear();
        taCatatan.clear();
        dpTanggal.setValue(LocalDate.now());
        tgPrioritas.selectToggle(rbSedang);
        cbKonfirmasi.setSelected(false);
        hapusError(tfNama, lblErrNama);
        hapusError(tfLokasi, lblErrLokasi);
        hapusError(tfKhusus1, lblErrKhusus1);
        hapusError(tfKhusus2, lblErrKhusus2);
        hapusError(null, lblErrTanggal);
        hapusError(null, lblErrKonfirmasi);
    }

    private void setStatus(String pesan, String style) {
        lblStatusForm.setText(pesan);
        lblStatusForm.setStyle(style);
    }
}