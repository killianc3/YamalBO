package org.example.client.gateway;

import org.example.client.dto.NewMovie;

public interface MovieCollectionGateway {
    void addMovie(NewMovie movie);
}
