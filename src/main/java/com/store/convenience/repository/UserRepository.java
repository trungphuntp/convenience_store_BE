package com.store.convenience.repository;

import com.store.convenience.entity.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, String> {

    Optional<User> findByEmail(String email);

    @EntityGraph(attributePaths = {"role"})
    List<User> findAllByActiveTrue();

    @EntityGraph(attributePaths = {"role"})
    Optional<User> findByIdAndActiveTrue(String id);
}
