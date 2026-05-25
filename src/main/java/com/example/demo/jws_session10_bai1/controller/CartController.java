package com.example.demo.jws_session10_bai1.controller;

import com.example.demo.jws_session10_bai1.dto.CartItemRequest;
import com.example.demo.jws_session10_bai1.model.CartItem;
import com.example.demo.jws_session10_bai1.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {
    private final CartService cartService;

    @PostMapping("/add")
    public ResponseEntity<CartItem> addProduct(@Valid @RequestBody CartItemRequest request) {
        log.info(
                "Received add cart request userId={} productId={} quantity={}",
                request.getUserId(),
                request.getProductId(),
                request.getQuantity()
        );
        CartItem cartItem = cartService.addProduct(request);
        log.info(
                "Add cart request completed userId={} productId={} cartItemId={} totalQuantity={}",
                cartItem.getUserId(),
                cartItem.getProductId(),
                cartItem.getId(),
                cartItem.getQuantity()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(cartItem);
    }

    @GetMapping("/{userId}")
    public ResponseEntity<List<CartItem>> getCartByUserId(@PathVariable String userId) {
        log.info("Received get cart request userId={}", userId);
        List<CartItem> cartItems = cartService.findByUserId(userId);
        log.info("Get cart request completed userId={} itemCount={}", userId, cartItems.size());
        return ResponseEntity.ok(cartItems);
    }
}
