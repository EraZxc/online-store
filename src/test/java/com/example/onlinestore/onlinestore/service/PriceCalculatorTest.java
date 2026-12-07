package com.example.onlinestore.onlinestore.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PriceCalculatorTest {

    @Test
    void shouldCalculateDiscount() {

        PriceCalculator calculator = new PriceCalculator();

        double result = calculator.calculateDiscount(1000);

        assertEquals(900, result);
    }
}
