package org.example.virtual.controller;

import org.example.virtual.dto.VirtualServiceMovieDTO;
import org.example.virtual.service.VirtualMoviesInformationService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/movies")
public class MovieInformationController {

    private final VirtualMoviesInformationService service;

    public MovieInformationController(VirtualMoviesInformationService service) {
        this.service = service;
    }

    @GetMapping("/{title}")
    public VirtualServiceMovieDTO findMovieInformation(@PathVariable String title) {
        return service.findMovieInformation(title);
    }
}
