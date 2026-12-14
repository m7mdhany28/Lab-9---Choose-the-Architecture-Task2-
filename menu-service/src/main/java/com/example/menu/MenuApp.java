package com.example.menu;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@SpringBootApplication
public class MenuApp {
    public static void main(String[] args) {
        SpringApplication.run(MenuApp.class, args);
    }
}

// Menu Service: owns the menu data (the Restaurant team's part).
@RestController
class MenuController {
    private final Map<String, Double> menuPrices =
            new HashMap<>(Map.of("pizza", 120.0, "burger", 90.0));

    @GetMapping("/menu/price")
    public Double price(@RequestParam String item) {
        return menuPrices.get(item);
    }
}
