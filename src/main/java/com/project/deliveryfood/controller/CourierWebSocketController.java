package com.project.deliveryfood.controller;


import com.project.deliveryfood.dto.CourierResponse;
import com.project.deliveryfood.dto.GPSLocation;
import com.project.deliveryfood.enums.OrderStatus;
import com.project.deliveryfood.services.CourierService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.util.UUID;


@Slf4j
@Controller
public class CourierWebSocketController {

    @Autowired
    private CourierService courierService;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @MessageMapping("/courier/location")
    @SendTo("/topic/courier-location")
    public GPSLocation courierLocation() {
        log.info("courierLocation invoked");
        return courierService.updateLocation();
    }


}
