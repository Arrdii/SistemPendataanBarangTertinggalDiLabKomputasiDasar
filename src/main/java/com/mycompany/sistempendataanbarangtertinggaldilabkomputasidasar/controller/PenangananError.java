package com.mycompany.sistempendataanbarangtertinggaldilabkomputasidasar.controller;

import com.mycompany.sistempendataanbarangtertinggaldilabkomputasidasar.model.DataTidakValidException;
import com.mycompany.sistempendataanbarangtertinggaldilabkomputasidasar.model.KoleksiBarangTidakDitemukanException;
import com.mycompany.sistempendataanbarangtertinggaldilabkomputasidasar.util.DialogUtil;
import java.io.IOException;

public final class PenangananError {

    private PenangananError() {
    }

    public static String tampilkan(Exception e) {
        String pesan = (e.getMessage() == null) ? e.getClass().getSimpleName() : e.getMessage();

        if (e instanceof DataTidakValidException) {
            DialogUtil.warning("Data Tidak Valid", "Kolom: " + ((DataTidakValidException) e).getNamaField(), pesan);
        } else if (e instanceof KoleksiBarangTidakDitemukanException) {
            DialogUtil.error("Data Tidak Ditemukan", "Operasi gagal", pesan);
        } else if (e instanceof NumberFormatException) {
            DialogUtil.error("Format Angka Salah", "Input harus berupa angka bulat", pesan);
        } else if (e instanceof IOException) {
            DialogUtil.error("Gagal Mengakses File", "Operasi file gagal", pesan);
        } else if (e instanceof ClassNotFoundException) {
            DialogUtil.error("Format Data Tidak Dikenali", "File data tidak dapat dibaca", pesan);
        } else if (e instanceof NullPointerException) {
            DialogUtil.error("Kesalahan Data", "Terdapat data yang kosong (null)", "Periksa kembali isian Anda.");
            pesan = "Terdapat data yang kosong (null).";
        } else {
            DialogUtil.error("Kesalahan Tak Terduga", "Aplikasi tetap berjalan", pesan);
        }
        return pesan;
    }
}
