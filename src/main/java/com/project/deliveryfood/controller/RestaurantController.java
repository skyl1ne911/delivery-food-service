package com.project.deliveryfood.controller;


import com.project.deliveryfood.dto.MenuDTO;
import com.project.deliveryfood.dto.RestaurantRequest;
import com.project.deliveryfood.dto.RestaurantResponse;
import com.project.deliveryfood.entities.RestaurantEntity;
import com.project.deliveryfood.mapper.RestaurantMapper;
import com.project.deliveryfood.repository.RestaurantRepository;
import com.project.deliveryfood.services.RestaurantService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.StreamSupport;

@RestController
@Tag(name = "Restaurants", description = "Restaurants API")
@RequestMapping("/api/restaurants/")
public class RestaurantController {


    @Autowired
    private RestaurantService restaurantService;

    @Autowired
    private RestaurantRepository restaurantRepository;


    // Restaurant Section
    @Operation(summary = "create a restaurant")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "restaurant added to database", content = @Content(schema = @Schema(implementation = RestaurantResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid Data", content = @Content(schema = @Schema(implementation = IllegalArgumentException.class)))
    })
    @PostMapping("/create")
    public ResponseEntity<RestaurantResponse> create(@RequestBody RestaurantRequest restaurantRequest) {
        return ResponseEntity.status(201).body(RestaurantMapper.toResponse(restaurantService.create(restaurantRequest)));
    }

    @Operation(summary = "filter", description = "filter restaurants by kitchens and ratings")
    @GetMapping("/filter")
    public ResponseEntity<List<RestaurantResponse>> filterByKitchenAndRating(@RequestParam String kitchen, @RequestParam BigDecimal rating, @RequestParam Sort.Direction order) {
        return ResponseEntity.status(200).body(restaurantService.filterKitchenRating(kitchen, rating, order));
    }

    @Operation(summary = "update", description = "Update data of restaurants")
    @PutMapping("/update/{id}")
    public ResponseEntity<RestaurantResponse> update(@PathVariable UUID id, @RequestBody RestaurantRequest restaurantRequest) {
        return ResponseEntity.ok().body(restaurantService.updateRestaurant(id, restaurantRequest));
    }

    @Operation(summary = "delete", description = "Update status of restaurants to INACTIVE")
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        restaurantService.deactivateRestaurantStatus(id);
        return ResponseEntity.status(204).build();
    }

    @Operation(summary = "get rest", description = "Get all the information about the restaurant")
    @GetMapping("/get/{id}")
    public ResponseEntity<RestaurantResponse> getRestaurant(@PathVariable UUID id) {
        return restaurantRepository.findByUuid(id)
                .map(re -> ResponseEntity.ok().body(RestaurantMapper.toResponse(re)))
                .orElse(ResponseEntity.status(400).build());
    }



    // Dish Section
    @Operation(summary = "add dish", description = "Add dish to menu")
    @PostMapping("/{id}/menu/add")
    public ResponseEntity<MenuDTO> addToMenu(@PathVariable UUID id, @RequestBody MenuDTO dish) {
        return ResponseEntity.status(201).body(restaurantService.addToMenu(id, dish));
    }

    @Operation(summary = "get all", description = "Get all dish by UUID")
    @GetMapping("/{id}/menu/get-all")
    public List<MenuDTO> getAll(@PathVariable UUID id) {
        return restaurantRepository.findByUuid(id)
                .map(re -> re.getMenu().stream().map(RestaurantMapper::toDishDto).toList())
                .orElseThrow(() -> new EntityNotFoundException("restaurant not found"));
    }


    @Operation(summary = "update dish", description = "Update dish if exists by UUID or add")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Added new dish", content = @Content(schema = @Schema(implementation = UUID.class))),
            @ApiResponse(responseCode = "204", description = "Updated dish", content = @Content(schema = @Schema(implementation = UUID.class)))
    })
    @PutMapping("/menu/{id}/update")
    public ResponseEntity<UUID> updateDish(@PathVariable UUID id, @RequestBody MenuDTO menuDTO) {
        return restaurantService.updateMenu(id, menuDTO);
    }

    @Operation(summary = "available", description = "Change available to dish")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "changed available")
    })
    @PatchMapping("/{id}/menu/availability")
    public ResponseEntity<Void> changeDishAvailability(@PathVariable UUID id, @RequestParam boolean available) {
        restaurantService.menuAvailable(id, available);
        return ResponseEntity.status(204).build();
    }


    @Operation(summary = "delete dish", description = "Delete dish by UUID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "deleted", content = @Content(schema = @Schema(implementation = String.class)))
    })
    @DeleteMapping("/menu/{id}")
    public ResponseEntity<String> deleteDish(@PathVariable UUID id) {
        restaurantService.deleteMenu(id);
        return ResponseEntity.status(204).body("Dish has been deleted");
    }


    @PostMapping("/menu/add/category/{id}")
    public ResponseEntity<UUID> addCategory(@PathVariable UUID id, @RequestBody MenuDTO menuDTO) {
        return ResponseEntity.status(201).body(restaurantService.addCategory(id, menuDTO));
    }


    @GetMapping("/get-all")
    public List<RestaurantEntity> getAllRestaurants() {
        return StreamSupport.stream(restaurantRepository.findAll().spliterator(), false).toList();
    }

}
