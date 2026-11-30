package com.example.onlinestore.payment;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

@Service

public class KaspiPaymentService implements PaymentService{


    @Override
    public void pay() {
        System.out.println("Paying with Kaspi");
    }
}
