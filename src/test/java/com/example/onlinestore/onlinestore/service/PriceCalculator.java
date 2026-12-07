package com.example.onlinestore.onlinestore.service;

import org.springframework.stereotype.Service;

@Service
public class PriceCalculator {

    public double calculateDiscount(double price) {
        return price * 0.9;
    }

    public double addTax(double price) {
        return price + (price * 0.12);
    }

    public double calculateFinalPrice(double price) {
        double discountedPrice = calculateDiscount(price);
        return addTax(discountedPrice);
    }
}