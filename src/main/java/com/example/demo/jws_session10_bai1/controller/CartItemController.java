package com.example.demo.jws_session10_bai1.controller;

import com.example.demo.jws_session10_bai1.dto.CartItemRequest;
import com.example.demo.jws_session10_bai1.model.CartItem;
import com.example.demo.jws_session10_bai1.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/cart-items")
@RequiredArgsConstructor
public class CartItemController {
    private final CartService cartService;

    @PostMapping
    public ResponseEntity<CartItem> create(@Valid @RequestBody CartItemRequest request) {
        log.info(
                "Received create cart item request userId={} productId={} quantity={}",
                request.getUserId(),
                request.getProductId(),
                request.getQuantity()
        );
        CartItem cartItem = cartService.create(request);
        log.info("Create cart item request completed id={}", cartItem.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(cartItem);
    }

    @GetMapping
    public ResponseEntity<List<CartItem>> findAll() {
        log.info("Received find all cart items request");
        List<CartItem> cartItems = cartService.findAll();
        log.info("Find all cart items request completed itemCount={}", cartItems.size());
        return ResponseEntity.ok(cartItems);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CartItem> findById(@PathVariable Long id) {
        log.info("Received find cart item request id={}", id);
        CartItem cartItem = cartService.findById(id);
        log.info("Find cart item request completed id={}", id);
        return ResponseEntity.ok(cartItem);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CartItem> update(@PathVariable Long id, @Valid @RequestBody CartItemRequest request) {
        log.info(
                "Received update cart item request id={} userId={} productId={} quantity={}",
                id,
                request.getUserId(),
                request.getProductId(),
                request.getQuantity()
        );
        CartItem cartItem = cartService.update(id, request);
        log.info("Update cart item request completed id={}", cartItem.getId());
        return ResponseEntity.ok(cartItem);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        log.info("Received delete cart item request id={}", id);
        cartService.delete(id);
        log.info("Delete cart item request completed id={}", id);
        return ResponseEntity.noContent().build();
    }
}
