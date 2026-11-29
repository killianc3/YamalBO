package org.example.virtual.controller;

import org.example.virtual.dto.VirtualServiceMovieDTO;
import org.example.virtual.exception.MovieNotFoundException;
import org.example.virtual.exception.UpstreamServiceException;
import org.example.virtual.service.VirtualMoviesInformationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.net.URL;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MovieInformationController.class)
class MovieInformationControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private VirtualMoviesInformationService service;

    @Test
    void found_returns200WithJson() throws Exception {
        when(service.findMovieInformation("The Matrix")).thenReturn(new VirtualServiceMovieDTO(
                "The Matrix", 1999, "2024-03-12", 9, List.of("Action"), new URL("https://img/p.jpg"), List.of()));

        mvc.perform(get("/movies/{title}", "The Matrix"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("The Matrix"))
                .andExpect(jsonPath("$.points").value(9))
                .andExpect(jsonPath("$.posterPath").value("https://img/p.jpg"));
    }

    @Test
    void notFound_returns404() throws Exception {
        when(service.findMovieInformation("Unknown"))
                .thenThrow(new MovieNotFoundException("Walter has not seen the movie: Unknown", null));

        mvc.perform(get("/movies/{title}", "Unknown"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Walter has not seen the movie: Unknown"));
    }

    @Test
    void upstreamFailure_returns502() throws Exception {
        when(service.findMovieInformation("The Matrix"))
                .thenThrow(new UpstreamServiceException("Thrift movie service unavailable", null));

        mvc.perform(get("/movies/{title}", "The Matrix"))
                .andExpect(status().isBadGateway());
    }
}
