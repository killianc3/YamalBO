package org.example.client.gateway;

import org.example.client.gateway.rest.VirtualServiceRestGateway;
import org.example.client.gateway.thrift.ThriftMovieCollectionGateway;

public final class GatewayFactory {

    private static final String VIRTUAL_SERVICE_URL = "http://localhost:8081";
    private static final String THRIFT_SERVICE_URL = "http://localhost:8080/movies";

    private GatewayFactory() {
    }

    public static MovieInformationGateway movieInformationGateway() {
        return new VirtualServiceRestGateway(VIRTUAL_SERVICE_URL);
    }

    public static MovieCollectionGateway movieCollectionGateway() {
        return new ThriftMovieCollectionGateway(THRIFT_SERVICE_URL);
    }
}
