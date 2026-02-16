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

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Optional;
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
        var itemOpt = cartItemRepository.findByCartAndMenu(cart, menu);

        if (itemOpt.isPresent()) {
            CartItemEntity item = itemOpt.get();
            item.setTotal(item.getTotal()+1);
            if (item.isOldPrice()) {
                BigDecimal pricePerUnit = item.getPriceAtAdded().divide(BigDecimal.valueOf(item.getTotal() - 1), RoundingMode.HALF_UP);
                item.setPriceAtAdded(pricePerUnit.multiply(BigDecimal.valueOf(item.getTotal())));
            } else {
                item.setPriceAtAdded(menu.getPrice().multiply(BigDecimal.valueOf(item.getTotal())));
                item.setTimeBeforeAdded(LocalDateTime.now().plusMinutes(2));
            }
        } else {
            var item = new CartItemEntity(menu.getPrice());
            item.addRelations(cart, menu);
            item.setPriceAtAdded(menu.getPrice());
            cart.getPositions().add(item);
        }
    }


    @Transactional
    public void delete(UUID userId, UUID menuId) {
        UserEntity user = userRepository.findByUuid(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
        MenuEntity menu = menuRepository.findByUuid(menuId)
                .orElseThrow(() -> new EntityNotFoundException("Product not found"));

        var cart = user.getCart();

        CartItemEntity item = cartItemRepository.findByCartAndMenu(cart, menu)
                .orElseThrow(() -> new EntityNotFoundException("Item not in cart"));

        if (item.getTotal() > 1) {
            item.setTotal(item.getTotal() - 1);
            BigDecimal pricePerUnit = item.getPriceAtAdded().divide(BigDecimal.valueOf(item.getTotal() + 1), RoundingMode.HALF_UP);
            item.setPriceAtAdded(pricePerUnit.multiply(BigDecimal.valueOf(item.getTotal())));
        } else {
            cart.getPositions().remove(item);
            cartItemRepository.delete(item);
        }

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
            trackPrice(item, menu.getPrice(), value);
            return item;
        }).orElseGet(() -> {
            CartItemEntity item = new CartItemEntity();
            item.total = value;
            item.setPriceAtAdded(menu.getPrice().multiply(BigDecimal.valueOf(value)));

            item.addRelations(cart, menu);
            cart.getPositions().add(item);
            return item;
        });

        return new CartResponse(menu.getName(), cartItem.total, cartItem.getPriceAtAdded());
    }


    private void trackPrice(CartItemEntity cartItem, BigDecimal menuPrice, int value) {
        if (cartItem.isOldPrice()) {
            BigDecimal pricePerUnit = cartItem.getPriceAtAdded().divide(BigDecimal.valueOf(cartItem.total - value), RoundingMode.HALF_UP);
            cartItem.setPriceAtAdded(pricePerUnit.multiply(BigDecimal.valueOf(cartItem.total)));
        } else {
            cartItem.setPriceAtAdded(menuPrice.multiply(BigDecimal.valueOf(cartItem.total)));
            cartItem.setTimeBeforeAdded(LocalDateTime.now().plusMinutes(2));
        }
    }


    @Transactional
    public void clearCart(UUID userId) {
        UserEntity user = userRepository.findByUuid(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        user.setCart(new CartEntity());
    }

}
