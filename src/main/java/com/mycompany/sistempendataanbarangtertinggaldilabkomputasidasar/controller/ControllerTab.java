package com.mycompany.sistempendataanbarangtertinggaldilabkomputasidasar.controller;

import com.mycompany.sistempendataanbarangtertinggaldilabkomputasidasar.model.PengelolaPendataanBarang;

/**
 * Kelas dasar controller tab dashboard. Menerima Model dan konteks dashboard
 * melalui dependency injection setelah FXML dimuat.
 */
public abstract class ControllerTab {

    protected PengelolaPendataanBarang model;
    protected KonteksDashboard konteks;

    /**
     * Menyuntikkan dependensi ke controller.
     *
     * @param model objek Model bersama
     * @param konteks akses ke dashboard untuk refresh dan status
     */
    public void inisialisasi(PengelolaPendataanBarang model, KonteksDashboard konteks) {
        this.model = model;
        this.konteks = konteks;
    }

    /**
     * Menyegarkan tampilan tab berdasarkan keadaan Model saat ini.
     */
    public abstract void segarkan();
}
