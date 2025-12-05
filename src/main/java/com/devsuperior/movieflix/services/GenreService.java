package com.devsuperior.movieflix.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.devsuperior.movieflix.dto.GenreDTO;
import com.devsuperior.movieflix.entities.Genre;
import com.devsuperior.movieflix.repositories.GenreRepository;

@Service
public class GenreService {

    @Autowired
    private GenreRepository repository;

    public Page<GenreDTO>findAll(Pageable pageable){

        Page<Genre> entities = repository.findAll(pageable);

        return entities.map(GenreDTO::new);
    }


    public GenreDTO findById(Long id){

        Genre entity = repository.findById(id).get();

        return new GenreDTO(entity);
    }

}
