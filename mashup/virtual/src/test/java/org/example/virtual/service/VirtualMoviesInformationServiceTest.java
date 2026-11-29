package org.example.virtual.service;

import org.example.thrift.gen.MovieDto;
import org.example.tmdb.client.MovieInformationClient;
import org.example.tmdb.dto.CharacterDto;
import org.example.tmdb.dto.MovieInfoDto;
import org.example.tmdb.exception.MovieInfoNotFoundException;
import org.example.virtual.dto.VirtualServiceMovieDTO;
import org.example.virtual.exception.MovieNotFoundException;
import org.example.virtual.exception.UpstreamServiceException;
import org.example.virtual.thrift.ThriftMovieClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.URL;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class VirtualMoviesInformationServiceTest {

    private ThriftMovieClient thriftClient;
    private MovieInformationClient tmdbClient;
    private VirtualMoviesInformationService service;

    @BeforeEach
    void setUp() {
        thriftClient = mock(ThriftMovieClient.class);
        tmdbClient = mock(MovieInformationClient.class);
        service = new VirtualMoviesInformationService(thriftClient, tmdbClient);
    }

    private static URL url(String spec) {
        try {
            return new URL(spec);
        } catch (Exception e) {
            throw new IllegalArgumentException(e);
        }
    }

    @Test
    void combinesThriftAndTmdbInformation() throws Exception {
        CharacterDto neo = new CharacterDto("Neo", url("https://img/k.jpg"), "Keanu Reeves",
                "1964-09-02", null, "Beirut, Lebanon");
        when(thriftClient.findMovieByTitle("The Matrix"))
                .thenReturn(new MovieDto("The Matrix", (short) 1999, "2024-03-12", (short) 9));
        when(tmdbClient.findMovieInformation("The Matrix"))
                .thenReturn(new MovieInfoDto("The Matrix", List.of("Action"), url("https://img/p.jpg"),
                        1999, List.of(neo)));

        VirtualServiceMovieDTO result = service.findMovieInformation("The Matrix");

        assertEquals("The Matrix", result.title());
        assertEquals(1999, result.year());
        assertEquals("2024-03-12", result.visualisationDate());
        assertEquals(9, result.points());
        assertEquals(List.of("Action"), result.genre());
        assertEquals("https://img/p.jpg", result.posterPath().toString());
        assertEquals(List.of(neo), result.characters());
    }

    @Test
    void movieNotSeenByWalter_throwsNotFound_withoutCallingTmdb() throws Exception {
        when(thriftClient.findMovieByTitle("Unknown"))
                .thenThrow(new MovieNotFoundException("not seen", null));

        assertThrows(MovieNotFoundException.class, () -> service.findMovieInformation("Unknown"));
        verify(tmdbClient, never()).findMovieInformation(anyString());
    }

    @Test
    void movieMissingOnTmdb_throwsNotFound() throws Exception {
        when(thriftClient.findMovieByTitle("Home Video"))
                .thenReturn(new MovieDto("Home Video", (short) 2020, "2024-01-01", (short) 5));
        when(tmdbClient.findMovieInformation("Home Video"))
                .thenThrow(new MovieInfoNotFoundException("Not found", new FileNotFoundException("404")));

        assertThrows(MovieNotFoundException.class, () -> service.findMovieInformation("Home Video"));
    }

    @Test
    void tmdbSearchWithoutResult_throwsNotFound() throws Exception {
        when(thriftClient.findMovieByTitle("Home Video"))
                .thenReturn(new MovieDto("Home Video", (short) 2020, "2024-01-01", (short) 5));
        when(tmdbClient.findMovieInformation("Home Video"))
                .thenThrow(new MovieInfoNotFoundException("No movie found with title: Home Video"));

        assertThrows(MovieNotFoundException.class, () -> service.findMovieInformation("Home Video"));
    }

    @Test
    void tmdbFailure_throwsUpstreamError() throws Exception {
        when(thriftClient.findMovieByTitle("The Matrix"))
                .thenReturn(new MovieDto("The Matrix", (short) 1999, "2024-03-12", (short) 9));
        when(tmdbClient.findMovieInformation("The Matrix")).thenThrow(new MovieInfoNotFoundException("Failed", new IOException("HTTP 401")));

        assertThrows(UpstreamServiceException.class, () -> service.findMovieInformation("The Matrix"));
    }
}
