package org.example.client.gateway.thrift;

import org.apache.thrift.TException;
import org.apache.thrift.protocol.TBinaryProtocol;
import org.apache.thrift.transport.THttpClient;
import org.apache.thrift.transport.TTransport;
import org.example.client.dto.NewMovie;
import org.example.client.gateway.GatewayException;
import org.example.client.gateway.MovieCollectionGateway;
import org.example.thrift.gen.MovieDto;
import org.example.thrift.gen.MovieService;

public class ThriftMovieCollectionGateway implements MovieCollectionGateway {

    private final String url;

    public ThriftMovieCollectionGateway(String url) {
        this.url = url;
    }

    @Override
    public void addMovie(NewMovie movie) {
        MovieDto dto = new MovieDto(
                movie.title(),
                (short) movie.year(),
                movie.visualisationDate().toString(),
                (short) movie.points());

        TTransport transport = null;
        try {
            transport = new THttpClient(url);
            new MovieService.Client(new TBinaryProtocol(transport)).addMovie(dto);
        } catch (TException e) {
            throw new GatewayException("Cannot reach the Thrift movie service at " + url, e);
        } finally {
            if (transport != null) {
                transport.close();
            }
        }
    }
}
