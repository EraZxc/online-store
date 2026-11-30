package com.example.onlinestore.payment;

import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

public class CardPaymentService implements PaymentService {
    @Override
    public void pay(){
        System.out.println("Paying with Card");
    }
}
