package com.mycompany.sistempendataanbarangtertinggaldilabkomputasidasar;

public class DataTidakValidException extends Exception {

    private final String namaField;

    public DataTidakValidException(String namaField, String pesan) {
        super(pesan);
        this.namaField = namaField;
    }

    public String getNamaField() {
        return namaField;
    }
}