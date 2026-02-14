package com.project.deliveryfood.mapper;


import com.project.deliveryfood.dto.MenuDTO;
import com.project.deliveryfood.dto.RestaurantResponse;
import com.project.deliveryfood.entities.MenuEntity;
import com.project.deliveryfood.entities.RestaurantEntity;

public class RestaurantMapper {

    public static RestaurantResponse toResponse(RestaurantEntity re) {
        return RestaurantResponse.builder()
                .name(re.getName())
                .phone(re.getPhone())
                .address(re.getAddress())
                .uuid(re.getUuid())
                .email(re.getEmail())
                .kitchen(re.getKitchen())
                .rating(re.getRating())
                .build();
    }

    public static MenuDTO toDishDto(MenuEntity de) {
        return MenuDTO.builder()
                .name(de.getName())
                .size(de.getSize())
                .price(de.getPrice())
                .cookingTime(de.getCookingTime())
                .restId(de.getRestaurant().getUuid())
                .uuid(de.getUuid())
                .build();
    }
}
