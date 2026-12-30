package org.yearup.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Repository;
import org.yearup.models.CartItem;

import java.util.List;

@Repository
public interface ShoppingCartRepository extends JpaRepository<CartItem, Integer>
{
    List<CartItem> findByUserId(int userId);

    CartItem findByUserIdAndProductId(int userId, int productId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<CartItem> findByUserIdOrderByCartItemIdAsc(int userId);

    void deleteByUserId(int userId);

    CartItem findByUserIdAndProductIdAndVariantKey(
            int userId, int productId, String variantKey);

    CartItem findByUserIdAndCartItemId(
            int userId, int cartItemId);
}
