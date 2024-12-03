package domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

import java.time.LocalDate;

@Entity
public class Auto {

    @Id
    public Long id;

    public LocalDate garantie;
    public String farbe;
    public int vorbesitzer;
    //public modell Modell;
    //public Kennzeichen kennzeichen;
    //public Kauefer besitzer;

}
