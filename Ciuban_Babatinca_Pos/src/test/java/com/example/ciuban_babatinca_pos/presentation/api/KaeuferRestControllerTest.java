package com.example.ciuban_babatinca_pos.presentation.api;

import com.example.ciuban_babatinca_pos.domain.*;
import com.example.ciuban_babatinca_pos.service.AutoService;
import com.example.ciuban_babatinca_pos.service.KaeuferService;
import org.junit.jupiter.api.DisplayNameGeneration;
import org.junit.jupiter.api.DisplayNameGenerator;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@WebMvcTest(controllers = KaeuferRestController.class)
@DisplayNameGeneration(DisplayNameGenerator.ReplaceUnderscores.class)
class KaeuferRestControllerTest {

    private @Autowired MockMvc mockMvc;
    private @MockitoBean KaeuferService kaeuferService;

    @Test
    void get_all_autos_with_data_returns_200_0K() throws Exception {
        var vorname = "Alban";
        var nachname = "Babatinca";
        var kaeufer = new Kaeufer();
        var telefonnummer = new Telefonnummer("+430123456789");
        var email = new Email("alban@gmail.com");
        var  adresse = new Adresse("Wien","1000","Waltenhofengasse","5");
        kaeufer = new Kaeufer(vorname, nachname,telefonnummer,email,adresse);
        when(kaeuferService.getAll()).thenReturn(List.of(kaeufer));
        mockMvc.perform(get("/kaeufer"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].vorname").value("Alban"))
                .andExpect(jsonPath("$[0].nachname").value("Babatinca"))
                .andExpect(jsonPath("$[0].tel.value").value("+430123456789"))
                .andExpect(jsonPath("$[0].email.value").value("alban@gmail.com"))
                .andExpect(jsonPath("$[0].adresse.plz").value("1000"))
                .andExpect(jsonPath("$[0].adresse.strasse").value("Waltenhofengasse"))
                .andExpect(jsonPath("$[0].adresse.hausnr").value("5"));

    }

}