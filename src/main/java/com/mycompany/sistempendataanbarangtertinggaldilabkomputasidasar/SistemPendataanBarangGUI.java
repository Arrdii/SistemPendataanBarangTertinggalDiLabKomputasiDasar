package com.mycompany.sistempendataanbarangtertinggaldilabkomputasidasar;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ScrollPane;
import javafx.stage.WindowEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class SistemPendataanBarangGUI extends Application {

    private PengelolaPendataanBarang pengelola;
    private TransaksiPenanganan transaksi;

    private Stage primaryStage;
    private Scene sceneLogin;
    private Scene sceneDashboard;

    private Label lblPetugasAktif;
    private Label lblStatistik;
    private Label lblStatusBar;
    private TextArea taDaftarBarang;
    private TextArea taDaftarPetugas;
    private TextArea taHasilTransaksi;
    private TextArea taLog;
    private TextField tfCari;

    private static final String WARNA_NAVY = "#1E3A5F";
    private static final String STYLE_INFO = "-fx-font-size: 11px; -fx-text-fill: #666666;";
    private static final String STYLE_ERROR = "-fx-font-size: 11px; -fx-text-fill: #dc2626;";
    private static final String STYLE_OK = "-fx-font-size: 11px; -fx-text-fill: #0284c7;";
    private static final String FIELD_ERROR = "-fx-border-color: #dc2626; -fx-border-width: 1.5; -fx-border-radius: 3;";
    private static final String BTN_BIRU = "-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold;";
    private static final String BTN_BIRU_HOVER = "-fx-background-color: #1d4ed8; -fx-text-fill: white; -fx-font-weight: bold;";
    private static final String BTN_HIJAU = "-fx-background-color: #16a34a; -fx-text-fill: white; -fx-font-weight: bold;";
    private static final String BTN_HIJAU_HOVER = "-fx-background-color: #15803d; -fx-text-fill: white; -fx-font-weight: bold;";
    private static final String BTN_ABU = "-fx-background-color: #e2e8f0; -fx-text-fill: #1e293b;";
    private static final String STYLE_TEXTAREA = "-fx-font-family: 'Monospaced'; -fx-font-size: 12px;";
    private static final String STYLE_HEADER = "-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + WARNA_NAVY + ";";

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;

        pengelola = new PengelolaPendataanBarang();
        transaksi = new TransaksiPenanganan();
        pengelola.muatDataDariFile();

        sceneLogin = buatSceneLogin();
        sceneDashboard = buatSceneDashboard();

        primaryStage.setTitle("Sistem Pendataan Barang Tertinggal - Login Petugas");
        primaryStage.setScene(sceneLogin);
        primaryStage.setResizable(false);
        primaryStage.setMinWidth(440);
        primaryStage.setMinHeight(330);
        primaryStage.centerOnScreen();

        primaryStage.setOnCloseRequest((WindowEvent event) -> {
            Optional<ButtonType> jawaban = DialogUtil.konfirmasi(
                    "Keluar Aplikasi",
                    "Apakah Anda yakin ingin keluar?",
                    "Data barang & petugas akan otomatis disimpan ke data_barang.dat.");
            if (jawaban.isPresent() && DialogUtil.YA.equals(jawaban.get())) {
                pengelola.simpanDataKeFile();
                System.out.println("Aplikasi ditutup. Data otomatis tersimpan.");
            } else {
                event.consume();
            }
        });

        primaryStage.show();
    }

    private Scene buatSceneLogin() {
        VBox rootLogin = new VBox(14);
        rootLogin.setPadding(new Insets(25));
        rootLogin.setAlignment(Pos.CENTER);
        rootLogin.setStyle("-fx-background-color: #EEF3F8;");

        Label lblJudul = new Label("SISTEM PENDATAAN BARANG TERTINGGAL");
        lblJudul.setStyle("-fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: " + WARNA_NAVY + ";");
        Label lblSubjudul = new Label("Lab Komputasi Dasar - Silakan login (admin / admin123)");
        lblSubjudul.setStyle("-fx-font-size: 12px; -fx-text-fill: #555555;");

        GridPane gridForm = new GridPane();
        gridForm.setHgap(10);
        gridForm.setVgap(10);
        gridForm.setAlignment(Pos.CENTER);

        Label lblUser = new Label("Username:");

        TextField tfUsername = new TextField();
        tfUsername.setPromptText("Masukkan username...");
        tfUsername.setPrefWidth(220);

        Label lblPass = new Label("Password:");
        PasswordField pfPassword = new PasswordField();
        pfPassword.setPromptText("Masukkan password...");
        pfPassword.setPrefWidth(220);

        gridForm.add(lblUser, 0, 0);
        gridForm.add(tfUsername, 1, 0);
        gridForm.add(lblPass, 0, 1);
        gridForm.add(pfPassword, 1, 1);

        Label lblInfoLogin = new Label("Tips: Tekan Enter untuk masuk, atau ESC untuk reset form.");
        lblInfoLogin.setStyle(STYLE_INFO);

        Button btnLogin = new Button("Masuk");
        btnLogin.setStyle(BTN_BIRU);
        btnLogin.setPrefWidth(100);

        Button btnReset = new Button("Reset");
        btnReset.setStyle(BTN_ABU);
        btnReset.setPrefWidth(100);

        HBox boxTombol = new HBox(10, btnLogin, btnReset);
        boxTombol.setAlignment(Pos.CENTER);

        rootLogin.getChildren().addAll(lblJudul, lblSubjudul, gridForm, boxTombol, lblInfoLogin);
        Scene scene = new Scene(rootLogin, 460, 330);

        Runnable aksiLogin = () -> {
            String user = tfUsername.getText().trim();
            String pass = pfPassword.getText();

            tfUsername.setStyle("");
            pfPassword.setStyle("");

            if (user.isEmpty() || pass.isEmpty()) {
                if (user.isEmpty()) {
                    tfUsername.setStyle(FIELD_ERROR);
                }
                if (pass.isEmpty()) {
                    pfPassword.setStyle(FIELD_ERROR);
                }
                lblInfoLogin.setText("Username dan password tidak boleh kosong!");
                lblInfoLogin.setStyle(STYLE_ERROR);
                DialogUtil.warning("Validasi Login", "Data login belum lengkap",
                        "Username dan password wajib diisi.");
            } else if (user.equals("admin") && pass.equals("admin123")) {
                lblPetugasAktif.setText("Petugas: " + user);
                perbaruiSemuaTampilan();
                lblStatusBar.setText("Berhasil login sebagai " + user + ".");

                primaryStage.setTitle("Sistem Pendataan Barang Tertinggal - Dashboard Utama");
                primaryStage.setScene(sceneDashboard);
                primaryStage.setResizable(true);
                primaryStage.setMinWidth(900);
                primaryStage.setMinHeight(600);
                primaryStage.setWidth(1000);
                primaryStage.setHeight(660);
                primaryStage.centerOnScreen();

                tfUsername.clear();
                pfPassword.clear();
                lblInfoLogin.setText("Tips: Tekan Enter untuk masuk, atau ESC untuk reset form.");
                lblInfoLogin.setStyle(STYLE_INFO);
            } else {
                tfUsername.setStyle(FIELD_ERROR);
                pfPassword.setStyle(FIELD_ERROR);
                pfPassword.clear();
                lblInfoLogin.setText("Login gagal! Gunakan username 'admin' dan password 'admin123'.");
                lblInfoLogin.setStyle(STYLE_ERROR);
                DialogUtil.error("Login Gagal", "Username atau password salah",
                        "Silakan periksa kembali data login Anda.");
            }
        };

        tfUsername.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                pfPassword.requestFocus();
                event.consume();
            }
        });

        btnLogin.setOnAction(event -> aksiLogin.run());
        pfPassword.setOnAction(event -> aksiLogin.run());
        btnReset.setOnAction(event -> {
            tfUsername.clear();
            pfPassword.clear();
            lblInfoLogin.setText("Form login telah dibersihkan.");
            lblInfoLogin.setStyle(STYLE_INFO);
        });

        btnLogin.setOnMouseEntered(event -> btnLogin.setStyle(BTN_BIRU_HOVER));
        btnLogin.setOnMouseExited(event -> btnLogin.setStyle(BTN_BIRU));

        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                tfUsername.clear();
                pfPassword.clear();
                lblInfoLogin.setText("Shortcut [ESC] ditekan: Form direset.");
                lblInfoLogin.setStyle(STYLE_OK);
            }
        });

        return scene;
    }

    private Scene buatSceneDashboard() {
        BorderPane rootDashboard = new BorderPane();
        rootDashboard.setStyle("-fx-background-color: #EEF3F8;");
        HBox navbar = new HBox(15);
        navbar.setPadding(new Insets(12, 20, 12, 20));
        navbar.setAlignment(Pos.CENTER_LEFT);
        navbar.setStyle("-fx-background-color: " + WARNA_NAVY + ";");

        Label lblAppTitle = new Label("SISTEM PENDATAAN BARANG TERTINGGAL - LAB KOMPUTASI DASAR");
        lblAppTitle.setStyle("-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        lblPetugasAktif = new Label("Petugas: -");
        lblPetugasAktif.setStyle("-fx-text-fill: #e2e8f0; -fx-font-size: 13px;");

        Button btnLogout = new Button("Logout");
        btnLogout.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white; -fx-font-weight: bold;");

        navbar.getChildren().addAll(lblAppTitle, spacer, lblPetugasAktif, btnLogout);
        rootDashboard.setTop(navbar);

        VBox sidebar = new VBox(12);
        sidebar.setPadding(new Insets(15));
        sidebar.setPrefWidth(220);
        sidebar.setStyle("-fx-background-color: #e9eef5; -fx-border-color: #cbd5e1; -fx-border-width: 0 1 0 0;");

        Label lblMenu = new Label("PANEL KONTROL");
        lblMenu.setStyle("-fx-font-weight: bold; -fx-text-fill: " + WARNA_NAVY + ";");

        lblStatistik = new Label();
        lblStatistik.setWrapText(true);
        lblStatistik.setStyle("-fx-font-size: 12px; -fx-text-fill: #334155;");

        Button btnSimpanFile = new Button("Simpan Data (.dat)");
        btnSimpanFile.setMaxWidth(Double.MAX_VALUE);
        Button btnMuatFile = new Button("Muat Data dari File");
        btnMuatFile.setMaxWidth(Double.MAX_VALUE);
        Button btnRefresh = new Button("Muat Ulang Tampilan");
        btnRefresh.setMaxWidth(Double.MAX_VALUE);
        Button btnDataContoh = new Button("Isi Data Contoh");
        btnDataContoh.setMaxWidth(Double.MAX_VALUE);

        Label lblHintMouse = new Label("Tip: Klik ganda area daftar barang untuk refresh cepat.");
        lblHintMouse.setWrapText(true);
        lblHintMouse.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748b;");

        sidebar.getChildren().addAll(lblMenu, lblStatistik, btnSimpanFile,
                btnMuatFile, btnRefresh, btnDataContoh, lblHintMouse);
        rootDashboard.setLeft(sidebar);

        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        HBox barCari = new HBox(10);
        barCari.setAlignment(Pos.CENTER_LEFT);
        tfCari = new TextField();
        tfCari.setPromptText("Ketik nama barang untuk Live Search...");
        HBox.setHgrow(tfCari, Priority.ALWAYS);
        barCari.getChildren().addAll(new Label("Cari Barang:"), tfCari);

        taDaftarBarang = new TextArea();
        taDaftarBarang.setEditable(false);
        taDaftarBarang.setPrefRowCount(8);
        taDaftarBarang.setStyle(STYLE_TEXTAREA);
        VBox.setVgrow(taDaftarBarang, Priority.ALWAYS);

        VBox kontenBarang = new VBox(10, barCari, taDaftarBarang);
        kontenBarang.setPadding(new Insets(15));
        Tab tabBarang = new Tab("Data Barang", kontenBarang);

        Label lblPetugasHeader = new Label("Kelola Data Petugas");
        lblPetugasHeader.setStyle(STYLE_HEADER);

        TextField tfNip = new TextField();
        tfNip.setPromptText("Contoh: 1003");
        tfNip.setPrefWidth(200);
        TextField tfNamaPetugas = new TextField();
        tfNamaPetugas.setPromptText("Nama petugas");
        tfNamaPetugas.setPrefWidth(200);
        Button btnTambahPetugas = new Button("Tambah Petugas");
        btnTambahPetugas.setStyle(BTN_HIJAU);

        GridPane gridPetugas = new GridPane();
        gridPetugas.setHgap(10);
        gridPetugas.setVgap(8);
        gridPetugas.add(new Label("NIP:"), 0, 0);
        gridPetugas.add(tfNip, 1, 0);
        gridPetugas.add(new Label("Nama:"), 0, 1);
        gridPetugas.add(tfNamaPetugas, 1, 1);
        gridPetugas.add(btnTambahPetugas, 1, 2);

        taDaftarPetugas = new TextArea();
        taDaftarPetugas.setEditable(false);
        taDaftarPetugas.setStyle(STYLE_TEXTAREA);
        VBox.setVgrow(taDaftarPetugas, Priority.ALWAYS);

        Label lblErrPetugas = new Label();
        lblErrPetugas.setStyle(STYLE_ERROR);

        VBox kontenPetugas = new VBox(10, lblPetugasHeader, gridPetugas, lblErrPetugas,
                new Label("Daftar Petugas:"), taDaftarPetugas);
        kontenPetugas.setPadding(new Insets(15));
        Tab tabPetugas = new Tab("Petugas", kontenPetugas);

        Label lblTransaksiHeader = new Label("Transaksi Penanganan Barang");
        lblTransaksiHeader.setStyle(STYLE_HEADER);

        TextField tfNomorBarang = new TextField();
        tfNomorBarang.setPromptText("Nomor barang pada daftar (angka)");
        tfNomorBarang.setPrefWidth(240);
        TextField tfNipTransaksi = new TextField();
        tfNipTransaksi.setPromptText("NIP petugas yang menangani");
        tfNipTransaksi.setPrefWidth(240);
        Button btnProses = new Button("Proses Transaksi");
        btnProses.setStyle(BTN_BIRU);

        GridPane gridTransaksi = new GridPane();
        gridTransaksi.setHgap(10);
        gridTransaksi.setVgap(8);
        gridTransaksi.add(new Label("Nomor Barang:"), 0, 0);
        gridTransaksi.add(tfNomorBarang, 1, 0);
        gridTransaksi.add(new Label("NIP Petugas:"), 0, 1);
        gridTransaksi.add(tfNipTransaksi, 1, 1);
        Button btnPilihBarang = new Button("Pilih Barang...");
        btnPilihBarang.setStyle(BTN_ABU);
        Button btnInputNip = new Button("Input NIP...");
        btnInputNip.setStyle(BTN_ABU);
        gridTransaksi.add(btnPilihBarang, 2, 0);
        gridTransaksi.add(btnInputNip, 2, 1);
        gridTransaksi.add(btnProses, 1, 2);

        taHasilTransaksi = new TextArea();
        taHasilTransaksi.setEditable(false);
        taHasilTransaksi.setStyle(STYLE_TEXTAREA);
        taHasilTransaksi.setText("Hasil transaksi akan tampil di sini.");
        VBox.setVgrow(taHasilTransaksi, Priority.ALWAYS);

        VBox kontenTransaksi = new VBox(10, lblTransaksiHeader, gridTransaksi,
                new Label("Laporan Transaksi:"), taHasilTransaksi);
        kontenTransaksi.setPadding(new Insets(15));
        Tab tabTransaksi = new Tab("Transaksi", kontenTransaksi);

        Label lblLogHeader = new Label("Log Aktivitas (log_aktivitas.txt)");
        lblLogHeader.setStyle(STYLE_HEADER);
        Button btnMuatLog = new Button("Muat Log");
        btnMuatLog.setStyle(BTN_ABU);
        taLog = new TextArea();
        taLog.setEditable(false);
        taLog.setStyle(STYLE_TEXTAREA);
        VBox.setVgrow(taLog, Priority.ALWAYS);

        VBox kontenLog = new VBox(10, lblLogHeader, btnMuatLog, taLog);
        kontenLog.setPadding(new Insets(15));
        Tab tabLog = new Tab("Log Aktivitas", kontenLog);

        tabPane.getTabs().addAll(buatTabInputFXML(), tabBarang, tabPetugas, tabTransaksi, tabLog);
        rootDashboard.setCenter(tabPane);

        HBox statusBar = new HBox();
        statusBar.setPadding(new Insets(8, 15, 8, 15));
        statusBar.setStyle("-fx-background-color: #f1f5f9; -fx-border-color: #cbd5e1; -fx-border-width: 1 0 0 0;");
        lblStatusBar = new Label("Siap digunakan.");
        lblStatusBar.setStyle("-fx-font-size: 12px; -fx-text-fill: #334155;");
        statusBar.getChildren().add(lblStatusBar);
        rootDashboard.setBottom(statusBar);

        btnTambahPetugas.setOnAction(event -> {
            try {
                String nip = tfNip.getText().trim();
                String namaPetugas = tfNamaPetugas.getText().trim();
                List<String> galat = new ArrayList<>();
                tfNip.setStyle("");
                tfNamaPetugas.setStyle("");
                lblErrPetugas.setText("");

                if (nip.isEmpty()) {
                    tfNip.setStyle(FIELD_ERROR);
                    galat.add("NIP tidak boleh kosong.");
                } else if (!nip.matches("\\d{4,10}")) {
                    tfNip.setStyle(FIELD_ERROR);
                    galat.add("NIP harus berupa angka 4-10 digit.");
                } else if (pengelola.cariPetugas(nip) != null) {
                    tfNip.setStyle(FIELD_ERROR);
                    galat.add("NIP " + nip + " sudah terdaftar (duplikat).");
                }

                if (namaPetugas.isEmpty()) {
                    tfNamaPetugas.setStyle(FIELD_ERROR);
                    galat.add("Nama petugas tidak boleh kosong.");
                } else if (!namaPetugas.matches("[\\p{L} .']{3,40}")) {
                    tfNamaPetugas.setStyle(FIELD_ERROR);
                    galat.add("Nama hanya huruf/spasi, 3-40 karakter.");
                }

                if (!galat.isEmpty()) {
                    lblErrPetugas.setText(String.join("\n", galat));
                    lblStatusBar.setText("Gagal: data petugas tidak valid.");
                    DialogUtil.warning("Validasi Gagal", "Data petugas belum valid",
                            String.join("\n", galat));
                    return;
                }

                pengelola.tambahPetugas(new Petugas(nip, namaPetugas));
                tfNip.clear();
                tfNamaPetugas.clear();
                perbaruiSemuaTampilan();
                lblStatusBar.setText("Sukses: Petugas \"" + namaPetugas + "\" berhasil ditambahkan.");
                DialogUtil.info("Berhasil", "Petugas ditambahkan",
                        "Petugas \"" + namaPetugas + "\" (NIP " + nip + ") berhasil disimpan.");
            } catch (RuntimeException e) {
                DialogUtil.error("Kesalahan", "Gagal menambah petugas", String.valueOf(e.getMessage()));
            }
        });

        btnPilihBarang.setOnAction(event -> {
            List<String> pilihan = pengelola.getDaftarRingkasBarang();
            if (pilihan.isEmpty()) {
                DialogUtil.warning("Data Kosong", "Belum ada barang",
                        "Tambahkan barang terlebih dahulu pada tab Input Barang.");
                return;
            }
            Optional<String> hasil = DialogUtil.pilih("Pilih Barang", "Pilih barang yang akan ditangani",
                    "Barang:", pilihan);
            hasil.ifPresent(teks -> {
                try {
                    int nomor = Integer.parseInt(teks.split(" - ")[0].trim());
                    tfNomorBarang.setText(String.valueOf(nomor));
                    lblStatusBar.setText("Barang nomor " + nomor + " dipilih dari dialog.");
                } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
                    DialogUtil.error("Kesalahan", "Pilihan tidak dapat dibaca", e.getMessage());
                }
            });
        });

        btnInputNip.setOnAction(event -> {
            Optional<String> hasil = DialogUtil.inputTeks("Input NIP", "Masukkan NIP petugas",
                    "NIP:", tfNipTransaksi.getText());
            hasil.ifPresent(nip -> {
                tfNipTransaksi.setText(nip.trim());
                lblStatusBar.setText("NIP diisi lewat dialog input.");
            });
        });

        btnProses.setOnAction(event -> {
            tfNomorBarang.setStyle("");
            tfNipTransaksi.setStyle("");
            String teksNomor = tfNomorBarang.getText().trim();
            String nip = tfNipTransaksi.getText().trim();

            if (teksNomor.isEmpty() || nip.isEmpty()) {
                if (teksNomor.isEmpty()) {
                    tfNomorBarang.setStyle(FIELD_ERROR);
                }
                if (nip.isEmpty()) {
                    tfNipTransaksi.setStyle(FIELD_ERROR);
                }
                lblStatusBar.setText("Gagal: nomor barang dan NIP wajib diisi.");
                DialogUtil.warning("Validasi Gagal", "Data transaksi belum lengkap",
                        "Nomor barang dan NIP petugas wajib diisi.");
                return;
            }

            Optional<ButtonType> jawaban = DialogUtil.konfirmasi("Konfirmasi Transaksi",
                    "Proses penanganan barang no. " + teksNomor + "?",
                    "Status barang dapat berubah menjadi 'Sudah Dikembalikan'. Lanjutkan?");
            if (!jawaban.isPresent() || !DialogUtil.YA.equals(jawaban.get())) {
                lblStatusBar.setText("Transaksi dibatalkan.");
                return;
            }

            try {
                int nomor = Integer.parseInt(teksNomor);
                String hasil = pengelola.prosesTransaksiTeks(nomor, nip, transaksi);

                taHasilTransaksi.setText(hasil);
                perbaruiSemuaTampilan();
                lblStatusBar.setText("Transaksi penanganan barang no. " + nomor + " selesai.");
                DialogUtil.info("Transaksi Berhasil", "Penanganan barang selesai",
                        "Barang nomor " + nomor + " telah diproses. Lihat laporan pada kolom di bawah.");
            } catch (NumberFormatException e) {
                tfNomorBarang.setStyle(FIELD_ERROR);
                lblStatusBar.setText("Error: Nomor barang harus berupa angka!");
                DialogUtil.error("Format Salah", "Nomor barang harus berupa angka bulat",
                        "Input Anda: \"" + teksNomor + "\"");
            } catch (KoleksiBarangTidakDitemukanException e) {
                lblStatusBar.setText("Error: " + e.getMessage());
                DialogUtil.error("Data Tidak Ditemukan", "Transaksi gagal", e.getMessage());
            } catch (NullPointerException e) {
                lblStatusBar.setText("Error: terdapat data yang kosong.");
                DialogUtil.error("Kesalahan Data", "Terdapat data yang kosong (null)",
                        "Periksa kembali data barang dan petugas.");
            }
        });

        tfNipTransaksi.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                btnProses.fire();
                event.consume();
            }
        });

        btnSimpanFile.setOnAction(event -> {
            pengelola.simpanDataKeFile();
            lblStatusBar.setText("Data barang & petugas berhasil disimpan ke data_barang.dat.");
            DialogUtil.info("Penyimpanan Berhasil", "Data tersimpan",
                    "Data barang dan petugas disimpan ke data_barang.dat.");
        });

        btnMuatFile.setOnAction(event -> {
            Optional<ButtonType> jawaban = DialogUtil.konfirmasi("Muat Data",
                    "Muat ulang data dari file?",
                    "Perubahan yang belum disimpan akan tertimpa data dari file.");
            if (jawaban.isPresent() && DialogUtil.YA.equals(jawaban.get())) {
                pengelola.muatDataDariFile();
                tfCari.clear();
                perbaruiSemuaTampilan();
                lblStatusBar.setText("Data berhasil dimuat ulang dari data_barang.dat.");
            }
        });

        btnRefresh.setOnAction(event -> {
            tfCari.clear();
            perbaruiSemuaTampilan();
            lblStatusBar.setText("Tampilan berhasil dimuat ulang.");
        });

        btnDataContoh.setOnAction(event -> {
            int ditambah = isiDataContoh();
            perbaruiSemuaTampilan();
            lblStatusBar.setText(ditambah + " data contoh berhasil ditambahkan.");
            if (ditambah == 0) {
                DialogUtil.warning("Data Contoh", "Tidak ada data baru",
                        "Semua data contoh sudah ada (duplikat tidak ditambahkan).");
            } else {
                DialogUtil.info("Data Contoh", "Data contoh ditambahkan",
                        ditambah + " data contoh berhasil ditambahkan.");
            }
        });

        btnMuatLog.setOnAction(event -> {
            taLog.setText(pengelola.bacaLogAktivitasTeks());
            lblStatusBar.setText("Log aktivitas berhasil dimuat.");
        });

        btnLogout.setOnAction(event -> {
            Optional<ButtonType> jawaban = DialogUtil.konfirmasi("Logout",
                    "Keluar dari dashboard?", "Data akan disimpan otomatis sebelum logout.");
            if (!jawaban.isPresent() || !DialogUtil.YA.equals(jawaban.get())) {
                return;
            }
            pengelola.simpanDataKeFile();
            primaryStage.setTitle("Sistem Pendataan Barang Tertinggal - Login Petugas");
            primaryStage.setScene(sceneLogin);
            primaryStage.setResizable(false);
            primaryStage.setMinWidth(440);
            primaryStage.setMinHeight(330);
            primaryStage.setWidth(460);
            primaryStage.setHeight(360);
            primaryStage.centerOnScreen();
        });

        tfCari.setOnKeyReleased(event -> {
            String kataKunci = tfCari.getText();
            taDaftarBarang.setText(pengelola.cariBarangLiveTeks(kataKunci));
            lblStatusBar.setText("Filter pencarian aktif: \"" + kataKunci + "\"");
        });

        tfNomorBarang.setOnKeyTyped(event -> {
            if (!event.getCharacter().matches("\\d")) {
                event.consume();
            }
        });

        taDaftarBarang.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                tfCari.clear();
                perbaruiSemuaTampilan();
                lblStatusBar.setText("Double-click terdeteksi: Daftar barang disegarkan.");
            }
        });

        return new Scene(rootDashboard, 1000, 660);
    }

    private Tab buatTabInputFXML() {
        Tab tab = new Tab("Input Barang (FXML)");
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/FormBarang.fxml"));
            Parent form = loader.load();
            FormBarangController controller = loader.getController();
            controller.setPengelola(pengelola, this::perbaruiSemuaTampilan,
                    pesan -> lblStatusBar.setText(pesan));

            ScrollPane scroll = new ScrollPane(form);
            scroll.setFitToWidth(true);
            tab.setContent(scroll);
        } catch (IOException | RuntimeException e) {
            Label lblGagal = new Label("Gagal memuat FormBarang.fxml: " + e.getMessage());
            lblGagal.setStyle(STYLE_ERROR);
            VBox kotak = new VBox(lblGagal);
            kotak.setPadding(new Insets(15));
            tab.setContent(kotak);
            Platform.runLater(() -> DialogUtil.error("Gagal Memuat Form",
                    "File FormBarang.fxml tidak dapat dimuat",
                    "Pastikan FormBarang.fxml berada di folder resources pada package yang sama.\n" + e));
        }
        return tab;
    }

    private void perbaruiSemuaTampilan() {
        taDaftarBarang.setText(pengelola.getSemuaBarangTeks());
        taDaftarPetugas.setText(pengelola.getSemuaPetugasTeks());
        lblStatistik.setText(
                "Kapasitas Ruang: " + pengelola.getKapasitasRuang() + " barang\n\n"
                + "Total Barang    : " + pengelola.getJumlahBarang() + "\n"
                + " - Belum Diklaim: " + pengelola.getJumlahBarangByStatus(1) + "\n"
                + " - Dikembalikan : " + pengelola.getJumlahBarangByStatus(2) + "\n"
                + "Total Petugas   : " + pengelola.getJumlahPetugas());
    }

    private int isiDataContoh() {
        int ditambah = 0;
        BarangTertinggal[] contoh = {
            new BarangElektronik("Flashdisk Kingston", "Lab 1, meja 3", "10-12-2026", 1, "Kingston", "Baik"),
            new BarangElektronik("Charger Laptop", "Lab 2, meja 7", "11-12-2026", 1, "Asus", "Kabel lecet"),
            new BarangNonElektronik("Botol Minum", "Lab 1, meja 9", "11-12-2026", 1, "Biru", "Botol minum"),
            new BarangDokumen("KTM Mahasiswa", "Lab 3, pintu masuk", "12-12-2026", 1, "KTM", "Andi Saputra"),
            new BarangNonElektronik("Jaket Almamater", "Lab 2, kursi 4", "13-12-2026", 1, "Hitam", "Jaket")
        };

        for (BarangTertinggal b : contoh) {
            boolean duplikat = pengelola.isBarangDuplikat(
                    b.getNamaBarang(), b.getLokasiDitemukan(), b.getTanggalDitemukan());
            if (!duplikat && pengelola.getJumlahBarang() < pengelola.getKapasitasRuang()) {
                b.setPrioritas("Sedang");
                pengelola.tambahBarang(b);
                ditambah++;
            }
        }

        if (pengelola.cariPetugas("1001") == null) {
            pengelola.tambahPetugas(new Petugas("1001", "Budi Santoso"));
            ditambah++;
        }
        if (pengelola.cariPetugas("1002") == null) {
            pengelola.tambahPetugas(new Petugas("1002", "Sari Wulandari"));
            ditambah++;
        }
        return ditambah;
    }

    public static void main(String[] args) {
        launch(args);
    }
}