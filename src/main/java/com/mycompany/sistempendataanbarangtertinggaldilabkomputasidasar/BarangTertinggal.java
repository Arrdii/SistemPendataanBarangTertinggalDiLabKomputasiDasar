package com.mycompany.sistempendataanbarangtertinggaldilabkomputasidasar;

import java.io.Serializable;

public abstract class BarangTertinggal implements Serializable {

    private static final long serialVersionUID = 1L;

    private String namaBarang;
    private String lokasiDitemukan;
    private String tanggalDitemukan;
    private int status;

    private String prioritas;
    private String catatan;

    public BarangTertinggal(String namaBarang, String lokasiDitemukan,
            String tanggalDitemukan, int status) {
        this.namaBarang = namaBarang;
        this.lokasiDitemukan = lokasiDitemukan;
        this.tanggalDitemukan = tanggalDitemukan;
        this.status = status;
    }

    public String getNamaBarang() {
        return namaBarang;
    }

    public String getLokasiDitemukan() {
        return lokasiDitemukan;
    }

    public String getTanggalDitemukan() {
        return tanggalDitemukan;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getPrioritas() {
        return prioritas;
    }

    public void setPrioritas(String prioritas) {
        this.prioritas = prioritas;
    }

    public String getCatatan() {
        return catatan;
    }

    public void setCatatan(String catatan) {
        this.catatan = catatan;
    }

    public void tampilkanInfo() {
        System.out.println("Nama Barang     : " + namaBarang);
        System.out.println("Lokasi Ditemukan: " + lokasiDitemukan);
        System.out.println("Tanggal Ditemukan: " + tanggalDitemukan);

        if (status == 1) {
            System.out.println("Status          : Belum Diklaim");
        } else {
            System.out.println("Status          : Sudah Dikembalikan");
        }
    }

    public abstract void prosesBarang();

    public String getInfoTeks() {
    String statusBarang;

    if (status == 1) {
        statusBarang = "Belum Diklaim";
    } else {
        statusBarang = "Sudah Dikembalikan";
    }

    return "Nama Barang      : " + namaBarang
            + "\nLokasi Ditemukan : " + lokasiDitemukan
            + "\nTanggal Ditemukan: " + tanggalDitemukan
            + "\nStatus           : " + statusBarang
            + (prioritas == null ? "" : "\nPrioritas        : " + prioritas)
            + (catatan == null || catatan.isEmpty() ? "" : "\nCatatan          : " + catatan);
}

}