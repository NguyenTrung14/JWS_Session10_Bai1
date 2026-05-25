package com.example.demo.jws_session10_bai1.service;

import com.example.demo.jws_session10_bai1.dto.CartItemRequest;
import com.example.demo.jws_session10_bai1.exception.CartItemNotFoundException;
import com.example.demo.jws_session10_bai1.model.CartItem;
import com.example.demo.jws_session10_bai1.repository.CartItemRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CartService {
    private final CartItemRepository cartItemRepository;

    public synchronized CartItem addProduct(CartItemRequest request) {
        return cartItemRepository.findByUserIdAndProductId(request.getUserId(), request.getProductId())
                .map(existingItem -> increaseQuantity(existingItem, request.getQuantity()))
                .orElseGet(() -> createNewCartItem(request));
    }

    public CartItem create(CartItemRequest request) {
        CartItem cartItem = new CartItem(null, request.getUserId(), request.getProductId(), request.getQuantity());
        CartItem savedItem = cartItemRepository.save(cartItem);
        log.info(
                "Created cart item id={} userId={} productId={} quantity={}",
                savedItem.getId(),
                savedItem.getUserId(),
                savedItem.getProductId(),
                savedItem.getQuantity()
        );
        return savedItem;
    }

    public List<CartItem> findAll() {
        List<CartItem> cartItems = cartItemRepository.findAll();
        log.info("Fetched all cart items count={}", cartItems.size());
        return cartItems;
    }

    public CartItem findById(Long id) {
        CartItem cartItem = cartItemRepository.findById(id)
                .orElseThrow(() -> new CartItemNotFoundException(id));
        log.info("Fetched cart item id={} userId={} productId={}", id, cartItem.getUserId(), cartItem.getProductId());
        return cartItem;
    }

    public List<CartItem> findByUserId(String userId) {
        List<CartItem> cartItems = cartItemRepository.findByUserId(userId);
        log.info("Fetched cart items by userId={} count={}", userId, cartItems.size());
        return cartItems;
    }

    public CartItem update(Long id, CartItemRequest request) {
        if (!cartItemRepository.existsById(id)) {
            throw new CartItemNotFoundException(id);
        }

        CartItem updatedItem = new CartItem(id, request.getUserId(), request.getProductId(), request.getQuantity());
        CartItem savedItem = cartItemRepository.save(updatedItem);
        log.info(
                "Updated cart item id={} userId={} productId={} quantity={}",
                savedItem.getId(),
                savedItem.getUserId(),
                savedItem.getProductId(),
                savedItem.getQuantity()
        );
        return savedItem;
    }

    public void delete(Long id) {
        if (!cartItemRepository.existsById(id)) {
            throw new CartItemNotFoundException(id);
        }

        cartItemRepository.deleteById(id);
        log.info("Deleted cart item id={}", id);
    }

    private CartItem increaseQuantity(CartItem existingItem, Integer quantityToAdd) {
        Integer newQuantity = existingItem.getQuantity() + quantityToAdd;
        existingItem.setQuantity(newQuantity);
        CartItem savedItem = cartItemRepository.save(existingItem);
        log.info(
                "Increased existing cart item id={} userId={} productId={} quantityAdded={} totalQuantity={}",
                savedItem.getId(),
                savedItem.getUserId(),
                savedItem.getProductId(),
                quantityToAdd,
                savedItem.getQuantity()
        );
        return savedItem;
    }

    private CartItem createNewCartItem(CartItemRequest request) {
        CartItem savedItem = create(request);
        log.info(
                "Added new product to cart id={} userId={} productId={} quantity={}",
                savedItem.getId(),
                savedItem.getUserId(),
                savedItem.getProductId(),
                savedItem.getQuantity()
        );
        return savedItem;
    }
}
