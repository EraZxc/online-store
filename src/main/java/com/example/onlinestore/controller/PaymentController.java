package com.example.onlinestore.controller;

import com.example.onlinestore.payment.PaymentService;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.beans.factory.annotation.Qualifier;

@RestController
@RequestMapping("/api/payment")
@Component("card")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }
    @GetMapping
    public String pay() {
        paymentService.pay();
        return "Payment successful";
    }

}
