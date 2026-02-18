package com.project.deliveryfood.services;


import com.project.deliveryfood.dto.MenuDTO;
import com.project.deliveryfood.dto.RestaurantRequest;
import com.project.deliveryfood.dto.RestaurantResponse;
import com.project.deliveryfood.entities.MenuEntity;
import com.project.deliveryfood.entities.MenuItemEntity;
import com.project.deliveryfood.entities.RestaurantEntity;
import com.project.deliveryfood.enums.RestaurantStatus;
import com.project.deliveryfood.mapper.RestaurantMapper;
import com.project.deliveryfood.repository.MenuRepository;
import com.project.deliveryfood.repository.RestaurantRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;

@Service
public class RestaurantService {
    
    @Autowired
    private RestaurantRepository restaurantRepository;

    @Autowired
    private MenuRepository menuRepository;

    public RestaurantEntity create(RestaurantRequest restaurantRequest) {
        restaurantValidation(restaurantRequest);
        RestaurantEntity restaurant = new RestaurantEntity().fromRequest(restaurantRequest);
        return restaurantRepository.save(restaurant);
    }

    public List<RestaurantResponse> filterKitchenRating(String kitchen, BigDecimal rating, Sort.Direction order) {
        return restaurantRepository.filterByKitchenAndRating(kitchen, rating, Sort.by(order))
                .stream().map(RestaurantMapper::toResponse).toList();
    }

    public RestaurantResponse updateRestaurant(UUID uuid, RestaurantRequest restaurantRequest) {
       RestaurantEntity restaurant = restaurantRepository.findByUuid(uuid)
                .map(re -> re.update(restaurantRequest))
                .orElseGet(() -> new RestaurantEntity().fromRequest(restaurantRequest));
        return RestaurantMapper.toResponse(restaurantRepository.save(restaurant));
    }

    public void deactivateRestaurantStatus(UUID uuid) {
        restaurantRepository.findByUuid(uuid).ifPresent(re -> {
            re.setStatus(RestaurantStatus.CLOSE);
            restaurantRepository.save(re);
        });
    }


    @Transactional
    public UUID addToMenu(UUID uuid, MenuDTO menu) {
        RestaurantEntity restaurant = restaurantRepository.findByUuid(uuid)
                .orElseThrow(() -> new EntityNotFoundException("Restaurant not found"));

        MenuEntity menuEntity = MenuEntity.fromRequest(menu);
        restaurant.getPositions().add(menuEntity);
        menuEntity.setRestaurant(restaurant);

        return menuRepository.save(menuEntity).getUuid();
    }


    @Transactional
    public ResponseEntity<UUID> updateMenu(UUID dishId, MenuDTO dto) {
        java.util.Optional<MenuEntity> menuOpt = menuRepository.findByUuid(dishId);

        if (menuOpt.isPresent()) {
            MenuEntity menu = menuOpt.get();
            menu.setName(dto.getName());
            menu.setPrice(dto.getPrice());
            menu.setCookingTime(dto.getCookingTime());
            menu.setSize(dto.getSize());
            return ResponseEntity.status(204).body(menu.getUuid());
        } else {
            RestaurantEntity restaurant = restaurantRepository.findByUuid(dto.getRestId())
                    .orElseThrow(() -> new EntityNotFoundException("Restaurant not found"));

            MenuEntity newMenu = MenuEntity.fromRequest(dto);
            newMenu.setUuid(dto.getUuid());
            newMenu.setRestaurant(restaurant);

            MenuEntity savedMenu = menuRepository.save(newMenu);
            restaurant.getPositions().add(savedMenu);

            return ResponseEntity.status(201).body(savedMenu.getUuid());
        }
    }

    public void deleteMenu(UUID uuid) {
        menuRepository.deleteByUuid(uuid);
    }


    @Transactional
    public UUID addSubMenu(UUID menuId, MenuDTO menuDTO) {
        MenuEntity parent = menuRepository.findByUuid(menuId)
                .orElseThrow(() -> new EntityNotFoundException("menu not found"));

        MenuItemEntity subMenu = MenuItemEntity.builder()
                .price(menuDTO.getPrice())
                .size(menuDTO.getSize())
                .build();

        parent.addVariations(subMenu);

        return subMenu.getUuid();
    }


    @Transactional
    public void menuAvailable(UUID menuId, boolean available) {
        menuRepository.findByUuid(menuId).ifPresent(de -> de.setAvailable(available));
    }

    public void restaurantValidation(RestaurantRequest restaurantRequest) {
        validate(restaurantRequest, r -> !restaurantRepository.existsByName(r.getName()), "Restaurant by that name already exists");
        validate(restaurantRequest, r -> !restaurantRepository.existsByEmail(r.getEmail()), "Restaurant with that email already exists");
        validate(restaurantRequest, r -> !restaurantRepository.existsByPhone(r.getPhone()), "Restaurant with that phone already exists");
    }
    private <T> void validate(T req, Predicate<T> cond, String message) {
        if (!cond.test(req)) {
            throw new IllegalArgumentException(message);
        }
    }
}
