package com.project.deliveryfood.services;


import com.project.deliveryfood.dto.PaymentRequest;
import com.project.deliveryfood.entities.OrderEntity;
import com.project.deliveryfood.entities.UserEntity;
import com.project.deliveryfood.entities.WalletEntity;
import com.project.deliveryfood.enums.OrderStatus;
import com.project.deliveryfood.repository.OrderRepository;
import com.project.deliveryfood.repository.UserRepository;
import com.project.deliveryfood.repository.WalletRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class PaymentService {


    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private WalletRepository walletRepository;

    public void makePayment(PaymentRequest paymentRequest) {
        OrderEntity order = orderRepository.findByUuid(paymentRequest.orderId()).orElseThrow();

        if (order.getStatus() == OrderStatus.DELIVERED)
            throw new IllegalArgumentException("Invalid order status");

        if (paymentRequest.amount().compareTo(order.getTotalPrice()) < 0)
            throw new IllegalArgumentException("Doesn't enough money");

        WalletEntity wallet = walletRepository.findByUuid(order.getUser().getUuid()).orElseThrow();
        wallet.setBalance(paymentRequest.amount());


    }

}
