package com.project.deliveryfood;


import com.project.deliveryfood.dto.RestaurantRequest;
import com.project.deliveryfood.dto.RestaurantResponse;
import com.project.deliveryfood.entities.RestaurantEntity;
import com.project.deliveryfood.mapper.RestaurantMapper;
import com.project.deliveryfood.repository.MenuRepository;
import com.project.deliveryfood.repository.RestaurantRepository;
import com.project.deliveryfood.services.RestaurantService;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RestaurantTests {

    @InjectMocks
    private RestaurantService restaurantService;

    @Mock
    private RestaurantRepository restaurantRepository;

    @Mock
    private MenuRepository menuRepository;


    private UUID restId;
    private RestaurantEntity restaurantEntity;
    private RestaurantRequest restaurantRequest;

    @BeforeEach
    public void setUp() {
        restId = UUID.randomUUID();
        restaurantEntity = new RestaurantEntity();
        restaurantEntity.setEmail("email");


    }

    @Test
    void should_createRestaurant_when_RestReqValid() {
        RestaurantService spyService = spy(restaurantService);
        RestaurantRequest request = RestaurantRequest.builder()
                .phone("988888888")
                .email("email")
                .name("name")
                .kitchen("pizza")
                .rating(BigDecimal.valueOf(4))
                .address("address")
                .build();


        RestaurantEntity restaurant = new RestaurantEntity().fromRequest(request);

        doNothing().when(spyService).restaurantValidation(any());
        when(restaurantRepository.save(any(RestaurantEntity.class))).thenReturn(restaurant);

        RestaurantEntity result = spyService.create(request);

        assertThat(result.getName()).isEqualTo("name");
        verify(spyService).restaurantValidation(request);
        verify(restaurantRepository).save(any());

    }

    @Test
    void should_updateRestaurant_when_restaurantExistsAndRestaurantRequestValid() {
        RestaurantRequest request = new RestaurantRequest();
        request.setName("new name");

        RestaurantEntity updatedEntity = new RestaurantEntity();
        updatedEntity.setUuid(restId);
        updatedEntity.setName("new name");

        when(restaurantRepository.findByUuid(any(UUID.class))).thenReturn(Optional.of(restaurantEntity));
        when(restaurantRepository.save(any(RestaurantEntity.class))).thenReturn(updatedEntity);

        RestaurantResponse response = restaurantService.updateRestaurant(restId, request);

        assertThat(response.getName()).isEqualTo("new name");
        verify(restaurantRepository).save(argThat(entity -> entity.getName().equals(updatedEntity.getName())));
    }

    @Test
    void should_updateRestaurant_when_restaurantNotFound() {
        when(restaurantRepository.findByUuid(restId)).thenReturn(Optional.empty());

        when(restaurantRepository.save(any(RestaurantEntity.class)))
                .thenAnswer(i -> i.getArgument(0));

        var response = restaurantService.updateRestaurant(restId, restaurantRequest);

        assertThat(response).isNotNull();
        verify(restaurantRepository, times(1)).save(any(RestaurantEntity.class));
    }
}
