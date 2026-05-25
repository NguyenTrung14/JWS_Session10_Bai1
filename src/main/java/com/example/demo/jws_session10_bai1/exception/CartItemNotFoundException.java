package com.example.demo.jws_session10_bai1.exception;

public class CartItemNotFoundException extends RuntimeException {
    public CartItemNotFoundException(Long id) {
        super("Khong tim thay CartItem voi id: %d".formatted(id));
    }
}
