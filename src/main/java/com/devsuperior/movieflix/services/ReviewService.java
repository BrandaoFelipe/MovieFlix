package com.devsuperior.movieflix.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.devsuperior.movieflix.dto.ReviewDTO;
import com.devsuperior.movieflix.entities.Movie;
import com.devsuperior.movieflix.entities.Review;
import com.devsuperior.movieflix.entities.User;
import com.devsuperior.movieflix.repositories.MovieRepository;
import com.devsuperior.movieflix.repositories.ReviewRepository;
import com.devsuperior.movieflix.repositories.UserRepository;

@Service
public class ReviewService {

    @Autowired
    private ReviewRepository respository;

    @Autowired
    private MovieRepository movieRepository;

    @Autowired
    private UserRepository userRepository;

    @Transactional(readOnly = true)
    public ReviewDTO findById(Long id) {

        ReviewDTO dto = new ReviewDTO();

        Review entity = respository.findById(id).get();        

        toDTO(dto, entity);

        return dto;
    }

    @Transactional
    public ReviewDTO insert(ReviewDTO dto) {

        Review entity = new Review();

        toEntity(dto, entity);

        respository.save(entity);

        toDTO(dto, entity);

        return dto;
    }

    private Movie getMovie(Long id) {

        return movieRepository.findById(id).get();
    }

    private void toDTO(ReviewDTO dto, Review entity) {

        dto.setId(entity.getId());
        dto.setText(entity.getText());
        dto.setMovieId(entity.getMovie().getId());
        dto.setUserEmail(entity.getUser().getEmail());
        dto.setUserId(entity.getUser().getId());
        dto.setUserName(entity.getUser().getUsername());
    }

    private void toEntity(ReviewDTO dto, Review entity) {

        entity.setText(dto.getText());
        entity.setMovie(getMovie(dto.getMovieId()));
        entity.setUser(authenticated());
    }

    private User authenticated() {

        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();

            Jwt jwtPrincipal = (Jwt) auth.getPrincipal();

            String username = jwtPrincipal.getClaim("username");

            return userRepository.findByEmail(username);

        } catch (Exception e) {

            throw new UsernameNotFoundException("Invalid user");
        }
    }
}
