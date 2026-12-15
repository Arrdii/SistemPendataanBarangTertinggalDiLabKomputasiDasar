package com.mycompany.sistempendataanbarangtertinggaldilabkomputasidasar.controller;

import com.mycompany.sistempendataanbarangtertinggaldilabkomputasidasar.model.BarangTertinggal;
import com.mycompany.sistempendataanbarangtertinggaldilabkomputasidasar.model.PengelolaPendataanBarang;
import com.mycompany.sistempendataanbarangtertinggaldilabkomputasidasar.model.Petugas;
import java.util.List;

final class FormatTeks {

    private static final String GARIS = "--------------------------------------------";

    private FormatTeks() {
    }

    static String daftarBarang(PengelolaPendataanBarang model, String kataKunci) {
        boolean semua = kataKunci == null || kataKunci.trim().isEmpty();
        List<BarangTertinggal> tampil = model.cariBarangByKataKunci(kataKunci);

        if (model.getJumlahBarang() == 0) {
            return "Belum ada data barang.";
        }
        if (tampil.isEmpty()) {
            return "Tidak ada barang yang cocok dengan kata kunci: \"" + kataKunci.trim() + "\"";
        }

        StringBuilder teks = new StringBuilder();
        for (BarangTertinggal barang : tampil) {
            int nomor = model.getDaftarBarang().indexOf(barang) + 1;
            teks.append(nomor).append(". ").append(barang.getInfoTeks()).append("\n").append(GARIS).append("\n");
        }
        teks.append(semua ? "Jumlah Barang: " : "Ditemukan: ").append(tampil.size());
        if (!semua) {
            teks.append(" barang");
        }
        return teks.toString();
    }

    static String daftarPetugas(PengelolaPendataanBarang model) {
        if (model.getJumlahPetugas() == 0) {
            return "Belum ada data petugas.";
        }
        StringBuilder teks = new StringBuilder();
        for (Petugas petugas : model.getDaftarPetugas()) {
            teks.append(petugas.getInfoTeks()).append("\n").append(GARIS).append("\n");
        }
        teks.append("Jumlah Petugas: ").append(model.getJumlahPetugas());
        return teks.toString();
    }

    static String log(List<String> baris) {
        if (baris.isEmpty()) {
            return "Belum ada catatan aktivitas.";
        }
        return String.join("\n", baris);
    }

    static List<String> pilihanBarang(PengelolaPendataanBarang model) {
        List<String> pilihan = new java.util.ArrayList<>();
        int nomor = 1;
        for (BarangTertinggal barang : model.getDaftarBarang()) {
            pilihan.add(nomor + Konstanta.PEMISAH_PILIHAN + barang.getNamaBarang()
                    + " [" + barang.getStatusTeks() + "]");
            nomor++;
        }
        return pilihan;
    }

    static String statistik(PengelolaPendataanBarang model) {
        return "Total Barang      : " + model.getJumlahBarang() + " / " + model.getKapasitasRuang()
                + "\nBelum Diklaim     : " + model.getJumlahBarangByStatus(BarangTertinggal.BELUM_DIKLAIM)
                + "\nSudah Dikembalikan: " + model.getJumlahBarangByStatus(BarangTertinggal.SUDAH_DIKEMBALIKAN)
                + "\nTotal Petugas     : " + model.getJumlahPetugas();
    }
}
