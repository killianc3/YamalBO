package org.example.client.dto;

import java.time.LocalDate;

public record NewMovie(String title, int year, LocalDate visualisationDate, int points) {
}
