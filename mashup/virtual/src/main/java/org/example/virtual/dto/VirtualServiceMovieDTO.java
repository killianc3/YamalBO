package org.example.virtual.dto;

import org.example.tmdb.dto.CharacterDto;

import java.net.URL;
import java.util.List;

public record VirtualServiceMovieDTO(
        String title,
        int year,
        String visualisationDate,
        int points,
        List<String> genre,
        URL posterPath,
        List<CharacterDto> characters) {
}
