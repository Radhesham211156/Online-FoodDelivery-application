package com.onlinefooddelivery.entity;

import static com.onlinefooddelivery.entity.CustomerOrder.Status.*;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class CustomerOrderStatusTest {
    @Test
    void ordersMoveForwardOneStepAtATime() {
        assertThat(PLACED.canMoveTo(ACCEPTED)).isTrue();
        assertThat(PLACED.canMoveTo(REJECTED)).isTrue();
        assertThat(ACCEPTED.canMoveTo(PREPARING)).isTrue();
        assertThat(PREPARING.canMoveTo(OUT_FOR_DELIVERY)).isTrue();
        assertThat(OUT_FOR_DELIVERY.canMoveTo(DELIVERED)).isTrue();
    }

    @Test
    void skippingOrGoingBackIsNotAllowed() {
        assertThat(PLACED.canMoveTo(DELIVERED)).isFalse();
        assertThat(ACCEPTED.canMoveTo(PLACED)).isFalse();
        assertThat(DELIVERED.canMoveTo(PLACED)).isFalse();
        assertThat(REJECTED.canMoveTo(ACCEPTED)).isFalse();
    }
}
