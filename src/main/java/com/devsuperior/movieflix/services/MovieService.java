package com.devsuperior.movieflix.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.devsuperior.movieflix.dto.GenreDTO;
import com.devsuperior.movieflix.dto.MovieCardDTO;
import com.devsuperior.movieflix.dto.MovieDetailsDTO;
import com.devsuperior.movieflix.entities.Movie;
import com.devsuperior.movieflix.projections.MovieProjection;
import com.devsuperior.movieflix.repositories.GenreRepository;
import com.devsuperior.movieflix.repositories.MovieRepository;
import com.devsuperior.movieflix.services.exceptions.ResourceNotFoundException;
import com.devsuperior.movieflix.utils.Utils;

@Service
public class MovieService {

    @Autowired
    private MovieRepository repository;

    @Autowired
    private GenreRepository genreRepository;

    @Transactional(readOnly = true)
    public MovieDetailsDTO findById(Long id) {

        Movie entity = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Not found"));

        MovieDetailsDTO dto = new MovieDetailsDTO();

        toDetailsDTO(entity, dto);

        return dto;
    }

    @Transactional(readOnly = true)
    public Page<MovieCardDTO> findByGenre(Pageable pageable, String name, List<Long> genresId) {

        Page<MovieProjection> projection = repository.findAllByGenre(pageable, name, genresId);

        List<Long> movieIds = projection.map(x -> x.getId()).toList();

        List<Movie> entities = repository.findAllByMovieId(movieIds);

        entities = Utils.replace(projection.getContent(), entities);

        List<MovieCardDTO> response = entities.stream().map(x -> toMovieCardDTO(x)).toList();

        Page<MovieCardDTO> returnable = new PageImpl<>(response, projection.getPageable(), projection.getTotalElements());
        
        return returnable;
    }

    private void toDetailsDTO(Movie entity, MovieDetailsDTO dto) {

        dto.setId(entity.getId());
        dto.setTitle(entity.getTitle());
        dto.setSubTitle(entity.getSubTitle());
        dto.setYear(entity.getYear());
        dto.setImgUrl(entity.getImgUrl());
        dto.setSynopsis(entity.getSynopsis());
        dto.setGenre(getGenre(entity.getGenre().getId()));
    }

    private MovieCardDTO toMovieCardDTO(Movie entity) {

        MovieCardDTO dto = new MovieCardDTO();
        
        dto.setId(entity.getId());
        dto.setTitle(entity.getTitle());
        dto.setSubTitle(entity.getSubTitle());
        dto.setYear(entity.getYear());
        dto.setImgUrl(entity.getImgUrl()); 
        
        return dto;
    }

    private GenreDTO getGenre(Long id) {

        return new GenreDTO(genreRepository.findById(id).get());
    }
}
