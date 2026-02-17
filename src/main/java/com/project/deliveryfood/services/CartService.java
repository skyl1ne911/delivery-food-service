package com.project.deliveryfood.services;


import com.project.deliveryfood.dto.CartResponse;
import com.project.deliveryfood.entities.CartEntity;
import com.project.deliveryfood.entities.CartItemEntity;
import com.project.deliveryfood.entities.MenuEntity;
import com.project.deliveryfood.entities.UserEntity;
import com.project.deliveryfood.repository.CartItemRepository;
import com.project.deliveryfood.repository.CartRepository;
import com.project.deliveryfood.repository.MenuRepository;
import com.project.deliveryfood.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class CartService {


    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private MenuRepository menuRepository;


    @Transactional
    public void add(UUID userId, UUID menuId) {
        UserEntity user = userRepository.findByUuid(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
        MenuEntity menu = menuRepository.findByUuid(menuId)
                .orElseThrow(() -> new EntityNotFoundException("Menu not found"));
        
        var cart = user.getCart();

        CartItemEntity cartItem = cartItemRepository.findByCartAndMenu(cart, menu).map(item -> {
            item.total++;
            replaceOldPrice(item);
            return item;
        }).orElseGet(() -> {
            var item = new CartItemEntity(menu.getPrice());
            item.addRelations(cart, menu);
            item.setPriceAtAdded(menu.getPrice());
            cart.getPositions().add(item);
            return item;
        });

        cart.updateTotalSum(cartItem);
    }


    @Transactional
    public void delete(UUID userId, UUID menuId) {
        UserEntity user = userRepository.findByUuid(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
        MenuEntity menu = menuRepository.findByUuid(menuId)
                .orElseThrow(() -> new EntityNotFoundException("Product not found"));

        var cart = user.getCart();

        CartItemEntity cartItem = cartItemRepository.findByCartAndMenu(cart, menu)
                .orElseThrow(() -> new EntityNotFoundException("Item not in cart"));

        if (cartItem.getTotal() > 1) {
            cartItem.total--;
        } else {
            cart.getPositions().remove(cartItem);
            cartItemRepository.delete(cartItem);
        }

        cart.updateTotalSum(cartItem);
    }
    
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public CartResponse put(UUID userId, UUID menuId, int value) {
        UserEntity user = userRepository.findByUuid(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
        MenuEntity menu = menuRepository.findByUuid(menuId)
                .orElseThrow(() -> new EntityNotFoundException("Product not found"));

        CartEntity cart = user.getCart();

        CartItemEntity cartItem = cartItemRepository.findByCartAndMenu(cart, menu).map(item -> {
            item.total += value;
            replaceOldPrice(item);
            return item;
        }).orElseGet(() -> {
            CartItemEntity item = new CartItemEntity();
            item.total = value;
            item.addRelations(cart, menu);
            cart.getPositions().add(item);
            return item;
        });

        cart.updateTotalSum(cartItem);

        return new CartResponse(menu.getName(), cartItem.total, cartItem.getPriceAtAdded());
    }

    private void replaceOldPrice(CartItemEntity item) {
        if (item.isExpiredPrice()) return;
        item.setPriceAtAdded(item.getPriceAtAdded());
        item.updateTimer();
    }

    @Transactional
    public void clearCart(UUID userId) {
        UserEntity user = userRepository.findByUuid(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        user.setCart(new CartEntity());
    }

}
