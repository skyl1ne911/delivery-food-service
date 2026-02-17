package com.project.deliveryfood.enums;

public enum OrderStatus {
    CANCELLED(-1),
    READY(0),
    CONFIRMED(1),
    DELIVERED(2),
    NEW(10);

    final int value;

    OrderStatus(int i) {
        this.value = i;
    }
}
