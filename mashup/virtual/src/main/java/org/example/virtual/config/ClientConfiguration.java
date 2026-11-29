package org.example.virtual.config;

import org.example.tmdb.client.MovieInformationClient;
import org.example.tmdb.client.MovieInformationClientFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ClientConfiguration {

    // the TMDb client is created by its own factory (ex 3)
    @Bean
    public MovieInformationClient movieInformationClient() {
        return MovieInformationClientFactory.getClient();
    }
}
