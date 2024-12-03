package domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class Garage {

    @Id
    public Long id;

    public String bezeichnung;
    public int plaetze;

    //public Adresse adresse
    //public Mitarbeiter aufsicht
}
