package org.example.client.gateway;

import org.example.client.dto.MovieInformation;

public interface MovieInformationGateway {
    MovieInformation findMovieInformation(String title);
}
