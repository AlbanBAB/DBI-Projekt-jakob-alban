package com.example.ciuban_babatinca_pos.domain;

import jakarta.persistence.Embeddable;

@Embeddable
public class Modell {

    private String marke;
    private String modell;
    private String leistung;
    private int sitze;

    //private final Karosserie karosserie;
    //private final Getriebe getriebe;

    // Konstruktor muss später erneuert werden
    public Modell(String marke, String modell, String leistung, int sitze) {
        this.marke = marke;
        this.modell = modell;
        this.leistung = leistung;
        this.sitze = sitze;
    }

    //no-arg Konstruktor
    public Modell() {

    }
}
