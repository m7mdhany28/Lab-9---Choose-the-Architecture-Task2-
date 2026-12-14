package com.example.orders;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@SpringBootApplication
public class OrderApp {
    public static void main(String[] args) {
        SpringApplication.run(OrderApp.class, args);
    }
}

// Order Service: owns the orders data in its OWN database (Orders team).
@Entity
@Table(name = "orders")
class OrderRecord {
    @Id
    @GeneratedValue
    private Long id;
    private String customer;
    private String item;

    protected OrderRecord() {}

    OrderRecord(String customer, String item) {
        this.customer = customer;
        this.item = item;
    }
}

interface OrderRepository extends JpaRepository<OrderRecord, Long> {}

// It does NOT read the menu data directly; it asks the Menu Service over HTTP.
@RestController
class OrderController {
    private final OrderRepository repo;
    private final RestTemplate http = new RestTemplate();

    @Value("${menu.url}")
    private String menuUrl;

    OrderController(OrderRepository repo) {
        this.repo = repo;
    }

    @PostMapping("/orders")
    public String order(@RequestParam String customer, @RequestParam String item) {
        Double price;
        try {
            price = http.getForObject(menuUrl + "/menu/price?item={item}", Double.class, item);
        } catch (RestClientException e) {
            return "Error: menu service unavailable";
        }
        if (price == null) return "Error: not on the menu";
        repo.save(new OrderRecord(customer, item));
        return "Order for " + item + " costs " + price + " EGP";
    }
}
