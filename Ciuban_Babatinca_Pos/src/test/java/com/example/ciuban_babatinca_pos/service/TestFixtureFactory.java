package com.example.ciuban_babatinca_pos.service;

import com.example.ciuban_babatinca_pos.domain.*;

import java.time.LocalDate;

public class TestFixtureFactory {
    // src/test/java/com/example/ciuban_babatinca_pos/testfixtures/TestFixtureFactory.java



        public static Auto createAuto() {
            var kennzeichen = new Kennzeichen("W123455");
            var garantie = LocalDate.of(1990, 1, 1);
            var farbe = "Rot";
            var vorbesitzer = 1;
            var modell = new Modell("VW", "Polo", 150, 5, Karosserie.SUV, Getriebe.AUTOMATIK);
            var besitzer = new Kaeufer("David", "Ciuban", new Telefonnummer("+430123456789"), new Email("david@gmail.at"), new Adresse("Wien", "1100", "spengergasse", "5"));
            besitzer.setId(new Person.PersonId(99L));

            return Auto.builder()
                    .kennzeichen(kennzeichen)
                    .garantie(garantie)
                    .farbe(farbe)
                    .vorbesitzer(vorbesitzer)
                    .modell(modell)
                    .besitzer(besitzer)
                    .build();
        }

        public static Kaeufer createKaeufer() {
            var vorname = "Alban";
            var nachname = "Babatinca";
            var telefonnummer = new Telefonnummer("+430123456789");
            var email = new Email("alban@gmail.com");
            var adresse = new Adresse("Wien", "1000", "Waltenhofengasse", "5");
            return new Kaeufer(vorname, nachname, telefonnummer, email, adresse);
        }

        public static Garage createGarage() {
            var bezeichnung = "Garage 1";
            var plaetze = 10;
            var adresse = new Adresse("Wien", "1100", "Hauptstraße", "1");
            var mitarbeiter = createMitarbeiter();
            return  Garage.builder()
                    .bezeichnung(bezeichnung)
                    .plaetze(plaetze)
                    .adresse(adresse)
                    .aufsicht(mitarbeiter)
                    .build();
        }

        public static Mitarbeiter createMitarbeiter() {
            var vorname = "Max";
            var nachname = "Mustermann";
            var telefonnummer = new Telefonnummer("+430987654321");
            var email = new Email("max@mustermann.com");

            return new Mitarbeiter(vorname, nachname, telefonnummer, email, MitarbeiterTyp.AUFSICHT);
        }
    }

