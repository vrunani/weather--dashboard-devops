package com.weather.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.weather.model.WeatherData;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

@Service
public class WeatherService {

    @Value("${weather.api.key}")
    private String apiKey;

    private final WebClient webClient;
    private final ObjectMapper objectMapper;

    public WeatherService() {
        this.webClient = WebClient.builder()
                .baseUrl("https://api.openweathermap.org/data/2.5")
                .build();
        this.objectMapper = new ObjectMapper();
    }

    public WeatherData getWeather(String city) {
        try {
            String response = webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/weather")
                            .queryParam("q", city)
                            .queryParam("appid", apiKey)
                            .queryParam("units", "metric")
                            .build())
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            return parseWeatherData(response);

        } catch (Exception e) {
            WeatherData error = new WeatherData();
            error.setSuccess(false);
            if (e.getMessage() != null && e.getMessage().contains("404")) {
                error.setErrorMessage("City not found. Please check the city name.");
            } else if (e.getMessage() != null && e.getMessage().contains("401")) {
                error.setErrorMessage("Invalid API key. Please check your configuration.");
            } else {
                error.setErrorMessage("Unable to fetch weather data. Please try again.");
            }
            return error;
        }
    }

    private WeatherData parseWeatherData(String json) throws Exception {
        JsonNode root = objectMapper.readTree(json);
        WeatherData data = new WeatherData();

        data.setCity(root.path("name").asText());
        data.setCountry(root.path("sys").path("country").asText());
        data.setTemperature(root.path("main").path("temp").asDouble());
        data.setFeelsLike(root.path("main").path("feels_like").asDouble());
        data.setTempMin(root.path("main").path("temp_min").asDouble());
        data.setTempMax(root.path("main").path("temp_max").asDouble());
        data.setHumidity(root.path("main").path("humidity").asInt());
        data.setPressure(root.path("main").path("pressure").asInt());
        data.setWindSpeed(root.path("wind").path("speed").asDouble());
        data.setWindDeg(root.path("wind").path("deg").asInt());
        data.setVisibility(root.path("visibility").asInt(10000));

        JsonNode weather = root.path("weather").get(0);
        data.setDescription(capitalizeFirstLetter(weather.path("description").asText()));
        data.setMainCondition(weather.path("main").asText());
        data.setIconCode(weather.path("icon").asText());

        long sunrise = root.path("sys").path("sunrise").asLong();
        long sunset = root.path("sys").path("sunset").asLong();
        data.setSunrise(sunrise);
        data.setSunset(sunset);

        // Format time
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm");
        data.setLocalTime(Instant.now().atZone(ZoneOffset.UTC).format(DateTimeFormatter.ofPattern("HH:mm, EEE dd MMM")));

        data.setSuccess(true);
        return data;
    }

    private String capitalizeFirstLetter(String s) {
        if (s == null || s.isEmpty()) return s;
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    public String formatTime(long epochSeconds) {
        return Instant.ofEpochSecond(epochSeconds)
                .atZone(ZoneOffset.UTC)
                .format(DateTimeFormatter.ofPattern("HH:mm"));
    }
}