package com.devsuperior.movieflix.repositories;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.devsuperior.movieflix.entities.Movie;
import com.devsuperior.movieflix.projections.MovieProjection;

public interface MovieRepository extends JpaRepository<Movie, Long> {

        @Query(nativeQuery = true, value = """
                        SELECT tb_movie.id, tb_movie.title
                        FROM tb_movie
                        WHERE (:genresId IS NULL OR tb_movie.genre_id IN :genresId)
                        AND LOWER (tb_movie.title) LIKE LOWER(CONCAT('%', :title, '%'))
                        ORDER BY tb_movie.title ASC
                        """, countQuery = """
                        SELECT COUNT(tb_movie.id)
                        FROM tb_movie
                        WHERE (:genresId IS NULL OR tb_movie.genre_id IN :genresId)
                        AND LOWER(tb_movie.title) LIKE LOWER(CONCAT('%', :title, '%')) as total
                        
                           """)
        Page<MovieProjection> findAllByGenre(Pageable pageable, @Param("title") String title,
                        @Param("genresId") List<Long> genresId);

        @Query("SELECT obj FROM Movie obj JOIN FETCH obj.genre WHERE obj.id IN :movieIds")
        List<Movie> findAllByMovieId(@Param("movieIds") List<Long> movieIds);

}