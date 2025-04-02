package com.example.ciuban_babatinca_pos.projections;

import com.example.ciuban_babatinca_pos.domain.Auto;
import com.example.ciuban_babatinca_pos.domain.Kaeufer;
import com.example.ciuban_babatinca_pos.domain.Mitarbeiter;

public interface VertragProjection {
    Auto getAuto();
    Kaeufer getKaeufer();
    Mitarbeiter getVerkaeufer();
}
