# Movie Service Mashup

Walter White keeps a list of the movies he has watched, with the release year, the date he watched each one
and the score he gave. This project publishes that list as a Thrift web service, gets more information about
the movies from the TMDb REST API (genres, poster, cast), and puts both together in a Spring Boot REST service.
A command-line client lets the user look up a movie or add one.

## Modules

| Module | Exercise | Content | Runs on |
|---|---|---|---|
| `model` | 1 | Walter's movies, kept in memory | library |
| `thrift` | 2 | Thrift service on top of the model | Jetty with Gretty, port 8080 |
| `tmdb` | 3 | TMDb REST client | library |
| `virtual` | 4 | `VirtualMoviesInformationService`, combines Thrift and TMDb | Spring Boot, port 8081 |
| `client` | 5 | Command-line client | terminal |

## Requirements

You need Java 21 or newer and the Thrift compiler (`thrift`) in your `PATH`, because the build generates the Java classes
from `movie.thrift`. The TMDb API key is read from the `TMDB_API_KEY` environment variable, or else from the
`tmdb.api.key` system property, or else from `tmdb/src/main/resources/tmdb.properties`.

## Build and test

```
./gradlew build
```

The tests do not call TMDb, so they run without network and without a key.

## Run

Start the three programs in three terminals, in this order:

```
# Thrift service, http://localhost:8080/movies (press a key to stop)
./gradlew :thrift:appRun

# Virtual service, http://localhost:8081/movies/{title}
# PowerShell: $env:TMDB_API_KEY="<key>"   bash: export TMDB_API_KEY=<key>
./gradlew :virtual:bootRun

# Client
./gradlew :client:run --console=plain
```

The model starts with The Matrix, Inception and Interstellar. You can also try the virtual service directly with
`curl http://localhost:8081/movies/The%20Matrix`.

## How it works

The model and the TMDb client are singletons created by a factory (`MovieModelFactory`,
`MovieInformationClientFactory`), and the rest of the code only uses their interfaces. Each service has its own
DTOs. For example the Thrift `MovieDto` is flat and carries the viewing date as a string, and `MovieDtoMapper`
converts it from and to the model's `Movie`.

`VirtualMoviesInformationService` is a facade over the two sources. It asks the Thrift service first, and only
calls TMDb if Walter has seen the movie. Each field of the returned `VirtualServiceMovieDTO` comes from one
source only. Errors extend `VirtualServiceException`, which knows its HTTP status, and `ErrorHandler` turns them
into JSON errors: 404 when the movie is unknown, 502 when the Thrift service or TMDb fails.

The client has one class per menu entry (Command pattern). The commands use two gateway interfaces, one for the
REST service and one for the Thrift service, created by `GatewayFactory`, and the client parses the JSON into its
own DTOs.

The Thrift service runs as a servlet in Jetty, so several requests can arrive at the same time. That is why the
model methods are `synchronized` and why the virtual service opens a new Thrift transport for each call.

## Known limitations

Movies added with the client are lost when the Thrift service restarts, since the model is only in memory.
Titles are case sensitive. The release year is used to find the right movie on TMDb when several share a title, so
a wrong year gives a 404. Only the first 10 characters of the cast are returned. On Windows the client forces UTF-8 output
(`-Dstdout.encoding=UTF-8` in `client/build.gradle`), otherwise accented actor names are printed wrongly.
