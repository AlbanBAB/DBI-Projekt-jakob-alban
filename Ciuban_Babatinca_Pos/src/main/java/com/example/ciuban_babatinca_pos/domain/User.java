package com.example.ciuban_babatinca_pos.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Entity
@Table(name = "user")
public class User {

    @EmbeddedId
    private UserId id;

    @NotNull
    public String username;

    @NotNull
    public String password;

    @Embeddable
    public static record UserId(@NotNull @GeneratedValue long id) {
    }


}
