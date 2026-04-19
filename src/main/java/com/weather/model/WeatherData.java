package com.weather.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WeatherData {
    private String city;
    private String country;
    private double temperature;
    private double feelsLike;
    private double tempMin;
    private double tempMax;
    private int humidity;
    private int pressure;
    private double windSpeed;
    private int windDeg;
    private String description;
    private String mainCondition;
    private String iconCode;
    private long sunrise;
    private long sunset;
    private int visibility;
    private double dewPoint;
    private String localTime;
    private boolean success;
    private String errorMessage;
}