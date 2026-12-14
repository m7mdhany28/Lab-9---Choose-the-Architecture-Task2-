package com.example.orders;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import java.util.*;

@SpringBootApplication
public class OrderApp {
    public static void main(String[] args) {
        SpringApplication.run(OrderApp.class, args);
    }
}

// Order Service: owns the orders data (the Orders team's part).
// It does NOT read the menu data directly; it asks the Menu Service over HTTP.
@RestController
class OrderController {
    private final List<String> orders = new ArrayList<>();
    private final RestTemplate http = new RestTemplate();

    @Value("${menu.url}")
    private String menuUrl;

    @PostMapping("/orders")
    public String order(@RequestParam String customer, @RequestParam String item) {
        Double price;
        try {
            price = http.getForObject(menuUrl + "/menu/price?item={item}", Double.class, item);
        } catch (RestClientException e) {
            return "Error: menu service unavailable";
        }
        if (price == null) return "Error: not on the menu";
        orders.add(customer + ":" + item);
        return "Order for " + item + " costs " + price + " EGP";
    }
}
