package org.example.tmdb.client;

import org.example.tmdb.dto.MovieInfoDto;
import org.example.tmdb.exception.MovieInfoNotFoundException;

public interface MovieInformationClient {

    MovieInfoDto findMovieInformation(String title) throws MovieInfoNotFoundException;

    // several movies can share a title, the release year tells them apart
    default MovieInfoDto findMovieInformation(String title, int year) throws MovieInfoNotFoundException {
        return findMovieInformation(title);
    }
}
