package com.project.deliveryfood.dto;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GPSLocation {
    private double lat;
    private double lon;
}
