package com.library.service;

import com.library.dto.AuthorDTO;
import com.library.entity.Author;
import com.library.exception.ResourceNotFoundException;
import com.library.mapper.AuthorMapper;
import com.library.repository.AuthorRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
public class AuthorService {

    @Inject
    AuthorRepository authorRepository;

    @Inject
    AuthorMapper authorMapper;

    public List<AuthorDTO> findAll() {
        return authorRepository.listAll().stream()
                .map(authorMapper::toDTO)
                .collect(Collectors.toList());
    }

    public AuthorDTO findById(Long id) {
        Author author = authorRepository.findByIdOptional(id)
                .orElseThrow(() -> new ResourceNotFoundException("Author not found with id: " + id));
        return authorMapper.toDTO(author);
    }

    @Transactional
    public AuthorDTO create(AuthorDTO authorDTO) {
        Author author = authorMapper.toEntity(authorDTO);
        authorRepository.persist(author);
        return authorMapper.toDTO(author);
    }

    @Transactional
    public AuthorDTO update(Long id, AuthorDTO authorDTO) {
        Author author = authorRepository.findByIdOptional(id)
                .orElseThrow(() -> new ResourceNotFoundException("Author not found with id: " + id));
        authorMapper.updateEntity(author, authorDTO);
        return authorMapper.toDTO(author);
    }

    @Transactional
    public void delete(Long id) {
        Author author = authorRepository.findByIdOptional(id)
                .orElseThrow(() -> new ResourceNotFoundException("Author not found with id: " + id));
        authorRepository.delete(author);
    }
}
