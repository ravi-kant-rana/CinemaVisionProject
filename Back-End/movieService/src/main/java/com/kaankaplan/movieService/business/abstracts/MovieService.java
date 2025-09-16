package com.kaankaplan.movieService.business.abstracts;

import com.kaankaplan.movieService.entity.Movie;
import com.kaankaplan.movieService.entity.dto.MovieRequestDto;
import com.kaankaplan.movieService.entity.dto.MovieResponseDto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MovieService {

    List<MovieResponseDto> getAllDisplayingMoviesInVision();

    List<MovieResponseDto> getAllComingSoonMovies();

    MovieResponseDto getMovieByMovieId(int movieId);

    Movie getMovieById(int movieId);

    Movie addMovie(MovieRequestDto movieRequestDto);

    //Filter
    List<MovieResponseDto> findByMovieNameContainingIgnoreCaseAndGenreContainingIgnoreCaseAndLanguageContainingIgnoreCase(
            String movieName, String genre, String language);


}
