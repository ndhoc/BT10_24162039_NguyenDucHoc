package com.nguyenduchoc.bt10.dto;

public record TokenPair(String token, String refreshToken, long expiresInSeconds) {}
