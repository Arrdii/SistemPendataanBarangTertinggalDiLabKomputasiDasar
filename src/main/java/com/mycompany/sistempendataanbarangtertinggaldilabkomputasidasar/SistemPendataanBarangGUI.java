package com.mycompany.sistempendataanbarangtertinggaldilabkomputasidasar;

import javafx.application.Application;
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

        primaryStage.setOnCloseRequest(event -> {
            pengelola.simpanDataKeFile();
            System.out.println("Aplikasi ditutup. Data otomatis tersimpan.");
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

            if (user.equals("admin") && pass.equals("admin123")) {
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
                lblInfoLogin.setText("Login gagal! Gunakan username 'admin' dan password 'admin123'.");
                lblInfoLogin.setStyle(STYLE_ERROR);
            }
        };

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

        Label lblFormHeader = new Label("Tambah Barang Tertinggal Baru");
        lblFormHeader.setStyle(STYLE_HEADER);

        GridPane gridBarang = new GridPane();
        gridBarang.setHgap(10);
        gridBarang.setVgap(8);

        ComboBox<String> cbJenis = new ComboBox<>();
        cbJenis.getItems().addAll("Elektronik", "Non-Elektronik", "Dokumen");
        cbJenis.setValue("Elektronik");
        cbJenis.setPrefWidth(200);

        TextField tfNama = new TextField();
        tfNama.setPromptText("Contoh: Flashdisk Kingston");
        tfNama.setPrefWidth(200);

        TextField tfLokasi = new TextField();
        tfLokasi.setPromptText("Contoh: Lab 2, meja 5");
        tfLokasi.setPrefWidth(200);

        TextField tfTanggal = new TextField();
        tfTanggal.setPromptText("Contoh: 14-12-2026");
        tfTanggal.setPrefWidth(200);

        Label lblKhusus1 = new Label("Merek:");
        TextField tfKhusus1 = new TextField();
        tfKhusus1.setPromptText("Contoh: Kingston");
        tfKhusus1.setPrefWidth(200);

        Label lblKhusus2 = new Label("Kondisi:");
        TextField tfKhusus2 = new TextField();
        tfKhusus2.setPromptText("Contoh: Baik");
        tfKhusus2.setPrefWidth(200);

        Button btnTambah = new Button("Tambah Barang");
        btnTambah.setStyle(BTN_HIJAU);

        gridBarang.add(new Label("Jenis Barang:"), 0, 0);
        gridBarang.add(cbJenis, 1, 0);
        gridBarang.add(new Label("Nama Barang:"), 0, 1);
        gridBarang.add(tfNama, 1, 1);
        gridBarang.add(new Label("Lokasi Ditemukan:"), 0, 2);
        gridBarang.add(tfLokasi, 1, 2);
        gridBarang.add(new Label("Tanggal Ditemukan:"), 2, 0);
        gridBarang.add(tfTanggal, 3, 0);
        gridBarang.add(lblKhusus1, 2, 1);
        gridBarang.add(tfKhusus1, 3, 1);
        gridBarang.add(lblKhusus2, 2, 2);
        gridBarang.add(tfKhusus2, 3, 2);
        gridBarang.add(btnTambah, 3, 3);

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

        VBox kontenBarang = new VBox(10, lblFormHeader, gridBarang, barCari, taDaftarBarang);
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

        VBox kontenPetugas = new VBox(10, lblPetugasHeader, gridPetugas,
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

        tabPane.getTabs().addAll(tabBarang, tabPetugas, tabTransaksi, tabLog);
        rootDashboard.setCenter(tabPane);

        HBox statusBar = new HBox();
        statusBar.setPadding(new Insets(8, 15, 8, 15));
        statusBar.setStyle("-fx-background-color: #f1f5f9; -fx-border-color: #cbd5e1; -fx-border-width: 1 0 0 0;");
        lblStatusBar = new Label("Siap digunakan.");
        lblStatusBar.setStyle("-fx-font-size: 12px; -fx-text-fill: #334155;");
        statusBar.getChildren().add(lblStatusBar);
        rootDashboard.setBottom(statusBar);

        cbJenis.setOnAction(event -> {
            String jenis = cbJenis.getValue();
            if ("Elektronik".equals(jenis)) {
                lblKhusus1.setText("Merek:");
                tfKhusus1.setPromptText("Contoh: Kingston");
                lblKhusus2.setText("Kondisi:");
                tfKhusus2.setPromptText("Contoh: Baik");
            } else if ("Non-Elektronik".equals(jenis)) {
                lblKhusus1.setText("Warna:");
                tfKhusus1.setPromptText("Contoh: Hitam");
                lblKhusus2.setText("Jenis Barang:");
                tfKhusus2.setPromptText("Contoh: Botol minum");
            } else {
                lblKhusus1.setText("Jenis Dokumen:");
                tfKhusus1.setPromptText("Contoh: KTM");
                lblKhusus2.setText("Nama Pemilik:");
                tfKhusus2.setPromptText("Contoh: Andi Saputra");
            }
            tfKhusus1.clear();
            tfKhusus2.clear();
        });

        btnTambah.setOnAction(event -> {
            String jenis = cbJenis.getValue();
            String nama = tfNama.getText().trim();
            String lokasi = tfLokasi.getText().trim();
            String tanggal = tfTanggal.getText().trim();
            String khusus1 = tfKhusus1.getText().trim();
            String khusus2 = tfKhusus2.getText().trim();

            if (nama.isEmpty() || lokasi.isEmpty() || tanggal.isEmpty()
                    || khusus1.isEmpty() || khusus2.isEmpty()) {
                lblStatusBar.setText("Gagal: Semua kolom wajib diisi!");
                return;
            }
            if (pengelola.getJumlahBarang() >= pengelola.getKapasitasRuang()) {
                lblStatusBar.setText("Gagal: Ruang penyimpanan penuh (kapasitas "
                        + pengelola.getKapasitasRuang() + " barang).");
                return;
            }

            if ("Elektronik".equals(jenis)) {
                pengelola.tambahBarang(new BarangElektronik(
                        nama, lokasi, tanggal, 1, khusus1, khusus2));
            } else if ("Non-Elektronik".equals(jenis)) {
                pengelola.tambahBarang(new BarangNonElektronik(
                        nama, lokasi, tanggal, 1, khusus1, khusus2));
            } else {
                pengelola.tambahBarang(new BarangDokumen(
                        nama, lokasi, tanggal, 1, khusus1, khusus2));
            }

            tfNama.clear();
            tfLokasi.clear();
            tfTanggal.clear();
            tfKhusus1.clear();
            tfKhusus2.clear();
            perbaruiSemuaTampilan();
            lblStatusBar.setText("Sukses: Barang \"" + nama + "\" berhasil ditambahkan.");
        });

        btnTambahPetugas.setOnAction(event -> {
            String nip = tfNip.getText().trim();
            String namaPetugas = tfNamaPetugas.getText().trim();

            if (nip.isEmpty() || namaPetugas.isEmpty()) {
                lblStatusBar.setText("Gagal: NIP dan Nama petugas wajib diisi!");
            } else if (pengelola.cariPetugas(nip) != null) {
                lblStatusBar.setText("Gagal: NIP " + nip + " sudah terdaftar!");
            } else {
                pengelola.tambahPetugas(new Petugas(nip, namaPetugas));
                tfNip.clear();
                tfNamaPetugas.clear();
                perbaruiSemuaTampilan();
                lblStatusBar.setText("Sukses: Petugas \"" + namaPetugas + "\" berhasil ditambahkan.");
            }
        });

        btnProses.setOnAction(event -> {
            try {
                int nomor = Integer.parseInt(tfNomorBarang.getText().trim());
                String nip = tfNipTransaksi.getText().trim();
                String hasil = pengelola.prosesTransaksiTeks(nomor, nip, transaksi);

                taHasilTransaksi.setText(hasil);
                perbaruiSemuaTampilan();
                lblStatusBar.setText("Transaksi penanganan barang no. " + nomor + " selesai.");
            } catch (NumberFormatException e) {
                lblStatusBar.setText("Error: Nomor barang harus berupa angka!");
            } catch (KoleksiBarangTidakDitemukanException e) {
                lblStatusBar.setText("Error: " + e.getMessage());
            }
        });

        btnSimpanFile.setOnAction(event -> {
            pengelola.simpanDataKeFile();
            lblStatusBar.setText("Data barang & petugas berhasil disimpan ke data_barang.dat.");
        });

        btnMuatFile.setOnAction(event -> {
            pengelola.muatDataDariFile();
            tfCari.clear();
            perbaruiSemuaTampilan();
            lblStatusBar.setText("Data berhasil dimuat ulang dari data_barang.dat.");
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
        });

        btnMuatLog.setOnAction(event -> {
            taLog.setText(pengelola.bacaLogAktivitasTeks());
            lblStatusBar.setText("Log aktivitas berhasil dimuat.");
        });

        btnLogout.setOnAction(event -> {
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

        btnTambah.setOnMouseEntered(event -> {
            btnTambah.setStyle(BTN_HIJAU_HOVER);
            lblStatusBar.setText("Klik untuk menambahkan barang baru ke ruang penyimpanan.");
        });
        btnTambah.setOnMouseExited(event -> btnTambah.setStyle(BTN_HIJAU));

        taDaftarBarang.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                tfCari.clear();
                perbaruiSemuaTampilan();
                lblStatusBar.setText("Double-click terdeteksi: Daftar barang disegarkan.");
            }
        });

        return new Scene(rootDashboard, 1000, 660);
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

        pengelola.tambahBarang(new BarangElektronik("Flashdisk Kingston",
                "Lab 1, meja 3", "10-12-2026", 1, "Kingston", "Baik"));
        pengelola.tambahBarang(new BarangElektronik("Charger Laptop",
                "Lab 2, meja 7", "11-12-2026", 1, "Asus", "Kabel lecet"));
        pengelola.tambahBarang(new BarangNonElektronik("Botol Minum",
                "Lab 1, meja 9", "11-12-2026", 1, "Biru", "Botol minum"));
        pengelola.tambahBarang(new BarangDokumen("KTM Mahasiswa",
                "Lab 3, pintu masuk", "12-12-2026", 1, "KTM", "Andi Saputra"));
        pengelola.tambahBarang(new BarangNonElektronik("Jaket Almamater",
                "Lab 2, kursi 4", "13-12-2026", 1, "Hitam", "Jaket"));
        ditambah += 5;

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