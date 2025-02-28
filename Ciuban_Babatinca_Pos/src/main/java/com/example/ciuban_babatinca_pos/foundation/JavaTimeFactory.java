package com.example.ciuban_babatinca_pos.foundation;

import org.hibernate.annotations.Comment;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
public class JavaTimeFactory {


    public LocalDate getFutureDate(int yearsInFuture) {
        return LocalDate.now().plusYears(yearsInFuture);
    }
}
