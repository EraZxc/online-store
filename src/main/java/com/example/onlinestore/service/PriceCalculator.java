package com.example.onlinestore.service;
import org.springframework.stereotype.Service;
@Service
public class PriceCalculator {
    public double calculateDiscount(double price){
        return price * 0.9;
    }
}
