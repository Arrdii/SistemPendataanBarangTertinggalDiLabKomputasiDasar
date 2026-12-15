package com.mycompany.sistempendataanbarangtertinggaldilabkomputasidasar.controller;

import com.mycompany.sistempendataanbarangtertinggaldilabkomputasidasar.model.PengelolaPendataanBarang;

public abstract class ControllerTab {

    protected PengelolaPendataanBarang model;
    protected KonteksDashboard konteks;

    public void inisialisasi(PengelolaPendataanBarang model, KonteksDashboard konteks) {
        this.model = model;
        this.konteks = konteks;
    }

    public abstract void segarkan();
}
