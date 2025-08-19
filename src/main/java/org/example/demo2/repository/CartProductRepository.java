package org.example.demo2.repository;

import org.example.demo2.model.entity.Cart;
import org.example.demo2.model.entity.CartProduct;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import javax.swing.text.html.Option;
import java.util.List;
import java.util.Optional;

@Repository
public interface CartProductRepository extends JpaRepository<CartProduct, Integer> {
    List<CartProduct> findCartProductsByCartId(int cartId);

    Optional<CartProduct> findByCartIdAndProductId(Integer cartId, Integer productId);
    List<CartProduct> findAllByCartIdAndProductId(Integer cartId, Integer productId);
//    Cart findByUserID(Integer userID);

}
