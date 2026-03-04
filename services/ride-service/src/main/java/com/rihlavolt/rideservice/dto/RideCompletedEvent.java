package com.rihlavolt.rideservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RideCompletedEvent {
    private Long rideId;
    private String driverId;
}
