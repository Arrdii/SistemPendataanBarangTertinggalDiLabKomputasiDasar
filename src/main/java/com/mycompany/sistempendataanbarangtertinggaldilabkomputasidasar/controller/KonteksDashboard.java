package com.mycompany.sistempendataanbarangtertinggaldilabkomputasidasar.controller;

/**
 * Kontrak yang disediakan dashboard kepada controller tab untuk memperbarui
 * tampilan dan menampilkan status tanpa saling mengenal secara langsung.
 */
public interface KonteksDashboard {

    /**
     * Memperbarui seluruh tab dan statistik setelah data model berubah.
     */
    void perbaruiSemua();

    /**
     * Menampilkan pesan pada status bar dashboard.
     *
     * @param pesan teks status
     */
    void tampilkanStatus(String pesan);
}
