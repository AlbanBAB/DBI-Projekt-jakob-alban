package com.example.ciuban_babatinca_pos.domain;

import com.example.ciuban_babatinca_pos.persistence.Converter.GetriebeConverter;
import com.example.ciuban_babatinca_pos.persistence.Converter.KarosserieConverter;
import com.example.ciuban_babatinca_pos.persistence.Converter.MitarbeiterTypConverter;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class Modell {

    private String marke;
    private String modell;
    private String leistung;
    private int sitze;
    @Column(columnDefinition = KarosserieConverter.COLUMN_DEFINITION)
    private Karosserie karosserie;
    @Column(columnDefinition = GetriebeConverter.COLUMN_DEFINITION)
    private Getriebe getriebe;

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
