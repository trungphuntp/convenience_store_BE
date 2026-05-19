package com.store.convenience.repository;

import com.store.convenience.entity.Order;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    @EntityGraph(attributePaths = {"user"})
    List<Order> findAllByActiveTrue();

    @EntityGraph(attributePaths = {"user", "items", "items.product"})
    Optional<Order> findByIdAndActiveTrue(Long id);
}
