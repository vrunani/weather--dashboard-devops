package main.java.com.weather.controller;

import com.weather.model.WeatherData;
import com.weather.service.WeatherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

@Controller
public class WeatherController {

    @Autowired
    private WeatherService weatherService;

    // Home page - no city searched yet
    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("searched", false);
        return "index";
    }

    // Search for weather by city
    @GetMapping("/weather")
    public String getWeather(@RequestParam(name = "city", defaultValue = "") String city,
                             Model model) {
        if (city.trim().isEmpty()) {
            model.addAttribute("searched", false);
            model.addAttribute("error", "Please enter a city name.");
            return "index";
        }

        WeatherData weatherData = weatherService.getWeather(city.trim());
        model.addAttribute("searched", true);
        model.addAttribute("weather", weatherData);
        model.addAttribute("city", city.trim());

        if (weatherData.isSuccess()) {
            // Format sunrise/sunset
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm");
            String sunriseTime = Instant.ofEpochSecond(weatherData.getSunrise())
                    .atZone(ZoneOffset.UTC).format(fmt);
            String sunsetTime = Instant.ofEpochSecond(weatherData.getSunset())
                    .atZone(ZoneOffset.UTC).format(fmt);
            model.addAttribute("sunriseTime", sunriseTime);
            model.addAttribute("sunsetTime", sunsetTime);

            // Wind direction label
            model.addAttribute("windDirection", getWindDirection(weatherData.getWindDeg()));

            // Background gradient based on weather condition
            model.addAttribute("bgClass", getBackgroundClass(weatherData.getMainCondition()));
        }

        return "index";
    }

    private String getWindDirection(int degrees) {
        String[] directions = {"N", "NE", "E", "SE", "S", "SW", "W", "NW"};
        return directions[(int) Math.round(degrees / 45.0) % 8];
    }

    private String getBackgroundClass(String condition) {
        return switch (condition.toLowerCase()) {
            case "clear" -> "bg-clear";
            case "clouds" -> "bg-cloudy";
            case "rain", "drizzle" -> "bg-rain";
            case "thunderstorm" -> "bg-storm";
            case "snow" -> "bg-snow";
            case "mist", "fog", "haze" -> "bg-mist";
            default -> "bg-default";
        };
    }
}