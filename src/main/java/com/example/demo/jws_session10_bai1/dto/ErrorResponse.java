package com.example.demo.jws_session10_bai1.dto;

import java.util.Map;

public record ErrorResponse(String message, Map<String, String> errors) {
}
