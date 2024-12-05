package com.example.ciuban_babatinca_pos.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.jpa.domain.AbstractPersistable;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder

@Entity
@Table(name="kaeufer")
public class Kaeufer  {



    @EmbeddedId
    private KaueferId id;
    private String vorname;
    private String nachname;
    private LocalDate geburtdsdatum;
    // private Telefonnummer telefonnummer
    // private Email email
    // private Adresse adresse

  @Embeddable
  public record KaueferId (@GeneratedValue @NotNull Long id) {}


}
