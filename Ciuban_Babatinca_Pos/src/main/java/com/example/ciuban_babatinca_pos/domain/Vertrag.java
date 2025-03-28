package com.example.ciuban_babatinca_pos.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.jpa.domain.AbstractPersistable;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder

@Entity
@Table(name="vertraege")
public class Vertrag  {
    @EmbeddedId
    private VertragId id;


    @OneToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(foreignKey = @ForeignKey(name = "FK_vertrag_2_auto"))
    public Auto auto;


    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(foreignKey = @ForeignKey(name = "FK_vertraege_2_kaeufer"))
    public Kaeufer kaeufer;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(foreignKey = @ForeignKey(name = "FK_vertraege_2_verkaeufer"))
    public Mitarbeiter verkaeufer;


    @Embeddable
    public static record VertragId (@GeneratedValue @NotNull Long id){}
}
