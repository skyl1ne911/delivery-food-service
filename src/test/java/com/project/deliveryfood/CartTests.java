package com.project.deliveryfood;


import com.project.deliveryfood.dto.CartResponse;
import com.project.deliveryfood.entities.CartEntity;
import com.project.deliveryfood.entities.CartItemEntity;
import com.project.deliveryfood.entities.MenuEntity;
import com.project.deliveryfood.entities.UserEntity;
import com.project.deliveryfood.repository.CartItemRepository;
import com.project.deliveryfood.repository.CartRepository;
import com.project.deliveryfood.repository.MenuRepository;
import com.project.deliveryfood.repository.UserRepository;
import com.project.deliveryfood.services.CartService;
import org.instancio.Instancio;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Optional;
import java.util.UUID;


import static org.assertj.core.api.AssertionsForClassTypes.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class CartTests {

    @InjectMocks
    private CartService cartService;

    @Mock
    private CartRepository cartRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private MenuRepository menuRepository;

    @Mock
    private CartItemRepository cartItemRepository;


    @Test
    void should_updateTotalWithOldPrice_when_priceStillValid() {
        UUID userId = UUID.randomUUID();
        UUID menuId = UUID.randomUUID();

        var user = Instancio.create(UserEntity.class);
        var menu = Instancio.create(MenuEntity.class);
        menu.setPrice(new BigDecimal("200.00"));
        CartItemEntity existingItem = new CartItemEntity();
        existingItem.setTotal(1);
        existingItem.setPriceAtAdded(new BigDecimal("150.00"));
        existingItem.setTimeBeforeAdded(LocalDateTime.now().plusMinutes(2));

        when(userRepository.findByUuid(userId)).thenReturn(Optional.of(user));
        when(menuRepository.findByUuid(menuId)).thenReturn(Optional.of(menu));
        when(cartItemRepository.findByCartAndMenu(any(), any())).thenReturn(Optional.of(existingItem));

        cartService.add(userId, menuId);

        assertEquals(2, existingItem.getTotal());
        assertEquals(new BigDecimal("300.00"), existingItem.getPriceAtAdded());
    }

    @Test
    void should_updateTotalWithOldPrice_when_priceAlreadyInvalid() {
        UUID userId = UUID.randomUUID();
        UUID menuId = UUID.randomUUID();

        var user = Instancio.create(UserEntity.class);
        var menu = Instancio.create(MenuEntity.class);
        menu.setPrice(new BigDecimal("200.00"));
        CartItemEntity expiredItem = new CartItemEntity();
        expiredItem.setTotal(1);
        expiredItem.setPriceAtAdded(new BigDecimal("150.00"));
        expiredItem.setTimeBeforeAdded(LocalDateTime.now().minusMinutes(2));

        when(userRepository.findByUuid(userId)).thenReturn(Optional.of(user));
        when(menuRepository.findByUuid(menuId)).thenReturn(Optional.of(menu));
        when(cartItemRepository.findByCartAndMenu(any(), any())).thenReturn(Optional.of(expiredItem));

        cartService.add(userId, menuId);

        assertEquals(2, expiredItem.getTotal());
        assertEquals(new BigDecimal("400.00"), expiredItem.getPriceAtAdded());
        Assertions.assertTrue(expiredItem.getTimeBeforeAdded().isAfter(LocalDateTime.now()));
    }

    @Test
    void should_reduceTotalAndPrice_when_totalGreaterThan1() {
        UUID userId = UUID.randomUUID();
        UUID menuId = UUID.randomUUID();

        var user = Instancio.create(UserEntity.class);
        var menu = Instancio.create(MenuEntity.class);

        CartItemEntity expiredItem = new CartItemEntity();
        expiredItem.setTotal(2);
        expiredItem.setPriceAtAdded(new BigDecimal("300.00"));

        when(userRepository.findByUuid(userId)).thenReturn(Optional.of(user));
        when(menuRepository.findByUuid(menuId)).thenReturn(Optional.of(menu));
        when(cartItemRepository.findByCartAndMenu(any(), any())).thenReturn(Optional.of(expiredItem));

        cartService.delete(userId, menuId);

        assertThat(expiredItem.getTotal()).isEqualTo(1);
        assertThat(expiredItem.getPriceAtAdded()).isEqualTo(new BigDecimal("150.00"));

    }

    @Test
    void should_reduceTotalAndPrice_when_totalEqual1() {
        UUID userId = UUID.randomUUID();
        UUID menuId = UUID.randomUUID();

        var user = Instancio.create(UserEntity.class);
        var menu = Instancio.create(MenuEntity.class);
        var cart = user.getCart();

        CartItemEntity expiredItem = new CartItemEntity();
        expiredItem.setTotal(1);
        expiredItem.setPriceAtAdded(new BigDecimal("150.00"));
        expiredItem.setCart(cart);
        cart.setPositions(new ArrayList<>());
        cart.getPositions().add(expiredItem);

        when(userRepository.findByUuid(userId)).thenReturn(Optional.of(user));
        when(menuRepository.findByUuid(menuId)).thenReturn(Optional.of(menu));
        when(cartItemRepository.findByCartAndMenu(any(), any())).thenReturn(Optional.of(expiredItem));

        cartService.delete(userId, menuId);

        ArgumentCaptor<CartItemEntity> captor = ArgumentCaptor.forClass(CartItemEntity.class);
        verify(cartItemRepository).delete(captor.capture());

        assertEquals(new BigDecimal("150.00"), captor.getValue().getPriceAtAdded());
        assertTrue(cart.getPositions().isEmpty());
    }

    @Test
    void put_when_userAndMenuAndCartItemExists_returnResponse() {
        UUID userId = UUID.randomUUID();
        UUID menuId = UUID.randomUUID();
        int value = 10;

        var user = Instancio.create(UserEntity.class);
        var menu = Instancio.create(MenuEntity.class);

        var cart = user.getCart();

        CartItemEntity expiredItem = new CartItemEntity();
        expiredItem.setTotal(5);
        expiredItem.setPriceAtAdded(new BigDecimal("750.00"));
        expiredItem.setTimeBeforeAdded(LocalDateTime.now().plusMinutes(30));
        expiredItem.setCart(cart);

        cart.setPositions(new ArrayList<>());
        cart.getPositions().add(expiredItem);


        when(userRepository.findByUuid(userId)).thenReturn(Optional.of(user));
        when(menuRepository.findByUuid(menuId)).thenReturn(Optional.of(menu));
        when(cartItemRepository.findByCartAndMenu(any(), any())).thenReturn(Optional.of(expiredItem));

        CartResponse cartResponse = cartService.put(userId, menuId, value);

        assertEquals(new BigDecimal("2250.00"), cartResponse.getTotalPrice());
        assertEquals(15, cartResponse.getTotalUnits());
    }

    @Test
    void put_when_userAndMenu_returnResponse() {
        UUID userId = UUID.randomUUID();
        UUID menuId = UUID.randomUUID();
        int value = 7;

        var user = Instancio.create(UserEntity.class);
        var menu = Instancio.create(MenuEntity.class);
        menu.setPrice(new BigDecimal("183.00"));


        var cart = user.getCart();
        cart.setPositions(new ArrayList<>());

        when(userRepository.findByUuid(userId)).thenReturn(Optional.of(user));
        when(menuRepository.findByUuid(menuId)).thenReturn(Optional.of(menu));
        when(cartItemRepository.findByCartAndMenu(any(), any())).thenReturn(Optional.empty());

        CartResponse cartResponse = cartService.put(userId, menuId, value);

        assertEquals(new BigDecimal("1281.00"), cartResponse.getTotalPrice());
        assertEquals(7, cartResponse.getTotalUnits());
        assertEquals(1, user.getCart().getPositions().size());
    }
}
