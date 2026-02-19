package com.project.deliveryfood.controller;


import com.project.deliveryfood.dto.PaymentRequest;
import com.project.deliveryfood.dto.PaymentResponse;
import com.project.deliveryfood.services.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/payments")
public class PaymentController {


    @Autowired
    private PaymentService paymentService;

    @PostMapping
    public PaymentResponse makePayment(@RequestBody PaymentRequest paymentRequest) {
        String paymentId = UUID.randomUUID().toString();

        String url = "https://payment-provider.com/pay/" + paymentId;

        return new PaymentResponse(paymentId, url);

    }

}
