package org.example.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record MovieInformation(
        String title,
        int year,
        String visualisationDate,
        int points,
        List<String> genre,
        String posterPath,
        List<CharacterInformation> characters) {
}
