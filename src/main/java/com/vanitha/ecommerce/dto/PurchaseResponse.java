package com.vanitha.ecommerce.dto;

public record PurchaseResponse(
        Long productId,
        String productName,
        Integer purchasedQuantity,
        Integer remainingStock,
        String message
) {}
