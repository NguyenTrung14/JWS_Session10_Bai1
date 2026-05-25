package com.example.demo.jws_session10_bai1.repository;

import com.example.demo.jws_session10_bai1.model.CartItem;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class CartItemRepository {
    private final Map<Long, CartItem> cartItems = new ConcurrentHashMap<>();
    private final AtomicLong idSequence = new AtomicLong(1);

    public CartItem save(CartItem cartItem) {
        Long id = cartItem.getId();
        if (id == null) {
            id = idSequence.getAndIncrement();
            cartItem.setId(id);
        }

        CartItem stored = copyOf(cartItem);
        cartItems.put(id, stored);
        return copyOf(stored);
    }

    public List<CartItem> findAll() {
        return cartItems.values()
                .stream()
                .sorted(Comparator.comparing(CartItem::getId))
                .map(this::copyOf)
                .toList();
    }

    public Optional<CartItem> findById(Long id) {
        return Optional.ofNullable(cartItems.get(id)).map(this::copyOf);
    }

    public Optional<CartItem> findByUserIdAndProductId(String userId, String productId) {
        return cartItems.values()
                .stream()
                .filter(item -> item.getUserId().equals(userId) && item.getProductId().equals(productId))
                .findFirst()
                .map(this::copyOf);
    }

    public List<CartItem> findByUserId(String userId) {
        return cartItems.values()
                .stream()
                .filter(item -> item.getUserId().equals(userId))
                .sorted(Comparator.comparing(CartItem::getId))
                .map(this::copyOf)
                .toList();
    }

    public void deleteById(Long id) {
        cartItems.remove(id);
    }

    public boolean existsById(Long id) {
        return cartItems.containsKey(id);
    }

    public void deleteAll() {
        cartItems.clear();
        idSequence.set(1);
    }

    private CartItem copyOf(CartItem cartItem) {
        return new CartItem(
                cartItem.getId(),
                cartItem.getUserId(),
                cartItem.getProductId(),
                cartItem.getQuantity()
        );
    }
}
