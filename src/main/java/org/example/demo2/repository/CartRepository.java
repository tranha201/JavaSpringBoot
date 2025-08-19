package org.example.demo2.repository;

import org.example.demo2.model.entity.Cart;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CartRepository extends JpaRepository<Cart, Integer> {

    Optional<Cart> findByUserId(Integer userId);

    Optional<Cart> findByUserIdAndIsActive(int userId, boolean isActive);
}
