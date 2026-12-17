package org.example.virtual.service;

import org.example.thrift.gen.MovieDto;
import org.example.tmdb.client.MovieInformationClient;
import org.example.tmdb.dto.MovieInfoDto;
import org.example.tmdb.exception.MovieInfoNotFoundException;
import org.example.virtual.dto.VirtualServiceMovieDTO;
import org.example.virtual.exception.MovieNotFoundException;
import org.example.virtual.exception.UpstreamServiceException;
import org.example.virtual.thrift.ThriftMovieClient;
import org.springframework.stereotype.Service;

import java.io.FileNotFoundException;

@Service
public class VirtualMoviesInformationService {

    private final ThriftMovieClient thriftClient;
    private final MovieInformationClient tmdbClient;

    public VirtualMoviesInformationService(ThriftMovieClient thriftClient, MovieInformationClient tmdbClient) {
        this.thriftClient = thriftClient;
        this.tmdbClient = tmdbClient;
    }

    public VirtualServiceMovieDTO findMovieInformation(String title) {
        MovieDto seen = thriftClient.findMovieByTitle(title);
        MovieInfoDto info = findOnTmdb(seen);

        return new VirtualServiceMovieDTO(
                seen.getTitle(),
                seen.getYear(),
                seen.getVisualisationDate(),
                seen.getPoints(),
                info.getGenre(),
                info.getPosterPath(),
                info.getCharacters());
    }

    private MovieInfoDto findOnTmdb(MovieDto seen) {
        try {
            return tmdbClient.findMovieInformation(seen.getTitle(), seen.getYear());
        } catch (MovieInfoNotFoundException e) {
            // the TMDb client throws this for every error, the cause tells if the movie is really unknown
            Throwable cause = e.getCause();
            if (cause == null || cause instanceof FileNotFoundException) {
                throw new MovieNotFoundException("Movie not found on TMDb: " + seen.getTitle() + " (" + seen.getYear() + ")", e);
            }
            throw new UpstreamServiceException("TMDb unavailable", e);
        }
    }
}
