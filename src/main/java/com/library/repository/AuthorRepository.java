package com.library.repository;

import com.library.entity.Author;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class AuthorRepository implements PanacheRepository<Author> {

    public Optional<Author> findByName(String name) {
        return find("name", name).firstResultOptional();
    }

    public List<Author> findByNationality(String nationality) {
        return list("nationality", nationality);
    }
}
