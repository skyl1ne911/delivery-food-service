package com.project.deliveryfood;

import com.project.deliveryfood.dto.MenuDTO;
import com.project.deliveryfood.dto.UserRegister;
import com.project.deliveryfood.dto.UserRequest;
import com.project.deliveryfood.entities.MenuEntity;
import com.project.deliveryfood.entities.RestaurantEntity;
import com.project.deliveryfood.entities.UserEntity;
import com.project.deliveryfood.repository.MenuRepository;
import com.project.deliveryfood.repository.RestaurantRepository;
import com.project.deliveryfood.repository.UserRepository;
import com.project.deliveryfood.repository.UserSnapshotRepository;
import jakarta.persistence.EntityManager;
import org.instancio.Instancio;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.filter;
import static org.instancio.Select.field;


@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class DeliveryFoodApplicationTests {

    @LocalServerPort
    int port;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserSnapshotRepository userSnapshotRepository;

    @Autowired
    private RestaurantRepository restaurantRepository;

    @Autowired
    private MenuRepository menuRepository;


    private WebTestClient webTestClient;



    @BeforeEach
    public void onCreate() {
        webTestClient = WebTestClient.bindToServer().baseUrl("http://localhost:" + port).build();
    }

    @Test
    void user_createUser() {
        UserRegister payload = Instancio.create(UserRegister.class);

        webTestClient.post()
                .uri("/users/create")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(payload)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(String.class)
                .value(uuid -> {
                    assertThat(UUID.fromString(uuid)).isNotNull();

                    var user = userRepository.findByUuid(UUID.fromString(uuid)).orElseThrow();
                    assertThat(user.getEmail()).isEqualTo(payload.getEmail());
                    assertThat(user.getCart()).isNotNull();
                });
    }

    @Test
    void user_updateUser() {
        UserEntity user = UserEntity.builder()
                .email(Instancio.create(String.class))
                .password(Instancio.create(String.class))
                .username(Instancio.create(String.class))
                .build();

        UUID userId = userRepository.save(user).getUuid();

        UserRequest request = Instancio.create(UserRequest.class);
        webTestClient.put()
                .uri("/users/" + userId)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isNoContent();

        UserEntity updatedUser = userRepository.findByUuid(userId).orElseThrow();

        assertThat(updatedUser.getUsername()).isEqualTo(request.getUsername());

        var snapshots = userSnapshotRepository.findAll();
        assertThat(snapshots).hasSize(1);
        assertThat(snapshots.get(0).getUsername()).isEqualTo(user.getUsername());

    }

    @Test
    void restaurant_addCategoryToMenu() {
        MenuDTO menuDTO = Instancio.of(MenuDTO.class)
                .generate(field(MenuDTO::getPrice), gen -> gen.math().bigDecimal().min(BigDecimal.ZERO))
                .create();
        System.out.println(menuDTO.getPrice().longValue());

        MenuEntity menu = Instancio.of(MenuEntity.class)
                .ignore(field(MenuEntity::getUuid))
                .ignore(field(MenuEntity::getId))
                .ignore(field(MenuEntity::getCategories))
                .ignore(field(MenuEntity::getPositions))
                .ignore(field(MenuEntity::getOrderItems))
                .ignore(field(MenuEntity::getParent))
                .generate(field(MenuEntity::getPrice), gen -> gen.math().bigDecimal().min(BigDecimal.ZERO))
                .create();


        RestaurantEntity restaurant = Instancio.of(RestaurantEntity.class)
                .ignore(field(RestaurantEntity::getUuid))
                .ignore(field(RestaurantEntity::getId))
                .ignore(field(RestaurantEntity::getOrders))
                .ignore(field(RestaurantEntity::getPositions))
                .set(field(RestaurantEntity::getPositions), new ArrayList<>())
                .set(field(RestaurantEntity::getRating), new BigDecimal("3.3"))
                .create();

        restaurant.getPositions().add(menu);
        menu.setRestaurant(restaurant);

        restaurantRepository.save(restaurant);
        UUID menuId = menuRepository.save(menu).getUuid();

        webTestClient.post()
                .uri("/restaurants/menu/add/category/" + menuId)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(menuDTO)
                .exchange().expectStatus().isCreated()
                .expectBody(UUID.class).value(categoryId -> {
                    assertThat(categoryId).isNotNull();

                    MenuEntity category = menuRepository.findWithParentByUuid(categoryId).orElseThrow();
                    MenuEntity parent = menuRepository.findWithParentByUuid(menuId).orElseThrow();

                    assertThat(category.getParent().getUuid()).isEqualTo(menu.getUuid());
                    assertThat(parent.getCategories()).hasSize(1);
                });
    }
}
