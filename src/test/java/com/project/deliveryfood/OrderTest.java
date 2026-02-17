package com.project.deliveryfood;


import com.project.deliveryfood.entities.*;
import com.project.deliveryfood.repository.OrderRepository;
import com.project.deliveryfood.repository.UserRepository;
import com.project.deliveryfood.services.OrderService;
import org.instancio.Instancio;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.hibernate.validator.internal.util.Contracts.assertNotNull;
import static org.instancio.Select.field;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OrderTest {

    @InjectMocks
    private OrderService orderService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private OrderRepository orderRepository;

    @Test
    void makeOrder_when_userExists_returnUUID() {
        UUID userId = UUID.randomUUID();

        UserEntity user = Instancio.of(UserEntity.class)
                .ignore(field(UserEntity::getOrders))
                .ignore(field(CartEntity::getUser))
                .ignore(field(CartItemEntity::getMenu))
                .supply(field(CartEntity::getTotalSum), () -> new BigDecimal("500"))
                .create();

        CartItemEntity item = Instancio.of(CartItemEntity.class)
                .set(field(CartItemEntity::getCart), user.getCart())
                .create();

        user.getCart().setPositions(List.of(item));


        when(userRepository.findByUuid(userId)).thenReturn(Optional.of(user));

        OrderEntity savedOrder = new OrderEntity();
        savedOrder.setUuid(UUID.randomUUID());
        when(orderRepository.save(any(OrderEntity.class))).thenReturn(savedOrder);


        UUID resultId = orderService.makeOrder(userId);

        assertNotNull(resultId);
        verify(orderRepository, times(1)).save(any(OrderEntity.class));
    }


}
