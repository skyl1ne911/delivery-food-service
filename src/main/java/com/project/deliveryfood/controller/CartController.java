package com.project.deliveryfood.controller;


import com.project.deliveryfood.dto.CartResponse;
import com.project.deliveryfood.dto.MenuDTO;
import com.project.deliveryfood.entities.CartEntity;
import com.project.deliveryfood.entities.CartItemEntity;
import com.project.deliveryfood.entities.MenuEntity;
import com.project.deliveryfood.entities.UserEntity;
import com.project.deliveryfood.repository.CartItemRepository;
import com.project.deliveryfood.repository.CartRepository;
import com.project.deliveryfood.repository.MenuRepository;
import com.project.deliveryfood.repository.UserRepository;
import com.project.deliveryfood.services.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;


@RestController
@RequestMapping("/cart")
public class CartController {

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private CartService cartService;

    @PostMapping("/items")
    public ResponseEntity<Void> add(@RequestParam UUID userId, @RequestParam UUID menuId) {
        cartService.add(userId, menuId);
        return ResponseEntity.status(201).build();
    }

    @DeleteMapping("/items/{menuId}")
    public ResponseEntity<Void> delete(@PathVariable UUID menuId, @RequestParam UUID userId) {
        cartService.delete(userId, menuId);
        return ResponseEntity.status(204).build();
    }


    @PutMapping("/items/{menuId}")
    public ResponseEntity<CartResponse> more(@PathVariable UUID menuId, @RequestParam UUID userId, @RequestParam int value) {
        if (value < 1) throw new IllegalArgumentException("Value should be greater than 0");
        return ResponseEntity.status(204).body(cartService.put(userId, menuId, value));
    }

    @GetMapping("/items")
    public ResponseEntity<List<CartResponse>> getAll(@RequestParam UUID userId) {
        return ResponseEntity.status(201).body(cartItemRepository.findAllById(userId).stream()
                .map(item -> new CartResponse(item.getMenu().getName(), item.getTotal(), item.getPriceAtAdded())
                ).toList());
    }

    @DeleteMapping("items")
    public ResponseEntity<Void> clear(@RequestParam UUID userId) {
        cartService.clearCart(userId);
        return ResponseEntity.status(204).build();
    }
}
