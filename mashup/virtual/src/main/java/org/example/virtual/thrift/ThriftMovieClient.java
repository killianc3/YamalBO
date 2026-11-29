package org.example.virtual.thrift;

import org.apache.thrift.TException;
import org.apache.thrift.protocol.TBinaryProtocol;
import org.apache.thrift.transport.THttpClient;
import org.apache.thrift.transport.TTransport;
import org.example.thrift.gen.MovieDto;
import org.example.thrift.gen.MovieService;
import org.example.thrift.gen.ServiceMovieNotFoundException;
import org.example.virtual.exception.MovieNotFoundException;
import org.example.virtual.exception.UpstreamServiceException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class ThriftMovieClient {

    private final String url;

    public ThriftMovieClient(@Value("${thrift.url}") String url) {
        this.url = url;
    }

    public MovieDto findMovieByTitle(String title) {
        // a Thrift client is not thread safe, so one transport per call
        TTransport transport = null;
        try {
            transport = new THttpClient(url);
            return new MovieService.Client(new TBinaryProtocol(transport)).findMovieByTitle(title);
        } catch (ServiceMovieNotFoundException e) {
            throw new MovieNotFoundException("Walter has not seen the movie: " + title, e);
        } catch (TException e) {
            throw new UpstreamServiceException("Thrift movie service unavailable at " + url, e);
        } finally {
            if (transport != null) {
                transport.close();
            }
        }
    }
}
