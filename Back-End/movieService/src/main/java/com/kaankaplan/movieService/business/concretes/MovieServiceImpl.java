package com.kaankaplan.movieService.business.concretes;

import com.kaankaplan.movieService.business.abstracts.CategoryService;
import com.kaankaplan.movieService.business.abstracts.DirectorService;
import com.kaankaplan.movieService.business.abstracts.MovieService;
import com.kaankaplan.movieService.dao.MovieDao;
import com.kaankaplan.movieService.entity.Category;
import com.kaankaplan.movieService.entity.Director;
import com.kaankaplan.movieService.entity.Movie;
import com.kaankaplan.movieService.entity.dto.MovieRequestDto;
import com.kaankaplan.movieService.entity.dto.MovieResponseDto;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MovieServiceImpl implements MovieService {

    private final MovieDao movieDao;
    private final CategoryService categoryService;
    private final DirectorService directorService;
    private final WebClient.Builder webClientBuilder;

    private static final Logger log = LoggerFactory.getLogger(MovieServiceImpl.class);

    @Cacheable(value = "displaying_movies")
    @Override
    public List<MovieResponseDto> getAllDisplayingMoviesInVision() {
        log.info("Fetching all displaying movies from DB...");
        List<MovieResponseDto> movies = movieDao.getAllDisplayingMoviesInVision();
        log.info("Movies fetched: {}", movies.stream().map(MovieResponseDto::getMovieName).toList());
        return movies;
    }

    @Cacheable(value = "comingSoon_movies")
    @Override
    public List<MovieResponseDto> getAllComingSoonMovies() {
        log.info("Fetching all coming soon movies from DB...");
        List<MovieResponseDto> movies = movieDao.getAllComingSoonMovies();
        log.info("Coming soon movies fetched: {}", movies.stream().map(MovieResponseDto::getMovieName).toList());
        return movies;
    }

    @Override
    public MovieResponseDto getMovieByMovieId(int movieId) {
        log.info("Fetching movie by ID: {}", movieId);
        MovieResponseDto movie = movieDao.getMovieById(movieId);
        log.info("Movie fetched: {}", movie != null ? movie.getMovieName() : "Not Found");
        return movie;
    }

    @Override
    public Movie getMovieById(int movieId) {
        log.info("Fetching Movie entity by ID: {}", movieId);
        Movie movie = movieDao.getMovieByMovieId(movieId);
        log.info("Movie entity fetched: {}", movie != null ? movie.getMovieName() : "Not Found");
        return movie;
    }

    @CacheEvict(value = "comingSoonMovie", allEntries = true)
    @Override
    public Movie addMovie(MovieRequestDto movieRequestDto) {
        log.info("Adding new movie: {}", movieRequestDto.getMovieName());

        Boolean result = webClientBuilder.build().get()
                .uri("http://USERSERVICE/api/user/users/isUserAdmin")
                .header("Authorization", "Bearer " + movieRequestDto.getUserAccessToken())
                .retrieve()
                .bodyToMono(Boolean.class)
                .block();

        log.info("User admin check result: {}", result);

        if (Boolean.TRUE.equals(result)) {
            Category category = categoryService.getCategoryById(movieRequestDto.getCategoryId());
            Director director = directorService.getDirectorById(movieRequestDto.getDirectorId());

            log.info("Category fetched: {}", category != null ? category.getCategoryName() : "Not Found");
            log.info("Director fetched: {}", director != null ? director.getDirectorName() : "Not Found");

            Movie movie = Movie.builder()
                    .movieName(movieRequestDto.getMovieName())
                    .description(movieRequestDto.getDescription())
                    .duration(movieRequestDto.getDuration())
                    .releaseDate(movieRequestDto.getReleaseDate())
                    .movieTrailerUrl(movieRequestDto.getTrailerUrl())
                    .category(category)
                    .director(director)
                    .isDisplay(movieRequestDto.isInVision())
                    .build();

            log.info("Saving movie: {}", movie.getMovieName());
            Movie savedMovie = movieDao.save(movie);
            log.info("Movie saved successfully with ID: {}", savedMovie.getMovieId());
            return savedMovie;
        }

        log.error("Authorization failed while adding movie: {}", movieRequestDto.getMovieName());
        throw new RuntimeException("Authorization Error");
    }

    @Override
    public List<MovieResponseDto> findByMovieNameContainingIgnoreCaseAndGenreContainingIgnoreCaseAndLanguageContainingIgnoreCase(
            String movieName, String genre, String language) {
        log.info("Filtering movies with movieName: {}, genre: {}, language: {}", movieName, genre, language);

        List<Movie> movies = movieDao.findFilteredMovies(
                movieName != null && !movieName.isEmpty() ? movieName.toLowerCase() : null,
                genre != null && !genre.isEmpty() ? genre.toLowerCase() : null
        );

        log.info("Filtered movies found: {}", movies.stream().map(Movie::getMovieName).toList());

        List<MovieResponseDto> response = movies.stream()
                .map(m -> MovieResponseDto.builder()
                        .movieId(m.getMovieId())
                        .movieName(m.getMovieName())
                        .description(m.getDescription())
                        .releaseDate(m.getReleaseDate())
                        .categoryName(m.getCategory().getCategoryName())
                        .directorName(m.getDirector().getDirectorName())
                        .movieImageUrl(m.getImage() != null ? m.getImage().getImageUrl() : "/placeholder.jpg")
                        .movieTrailerUrl(m.getMovieTrailerUrl())
                        .build())
                .toList();

        log.info("Movies mapped to DTOs: {}", response.stream().map(MovieResponseDto::getMovieName).toList());
        return response;
    }
}
