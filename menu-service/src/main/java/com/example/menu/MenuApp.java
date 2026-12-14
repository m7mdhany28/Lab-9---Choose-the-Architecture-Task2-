package com.example.menu;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.web.bind.annotation.*;

@SpringBootApplication
public class MenuApp {
    public static void main(String[] args) {
        SpringApplication.run(MenuApp.class, args);
    }

    // Put the starting menu in the Menu database (save() is safe to repeat).
    @Bean
    CommandLineRunner seed(MenuItemRepository repo) {
        return args -> {
            repo.save(new MenuItem("pizza", 120.0));
            repo.save(new MenuItem("burger", 90.0));
        };
    }
}

// Menu Service: owns the menu data in its OWN database (Restaurant team).
@Entity
class MenuItem {
    @Id
    private String name;
    private double price;

    protected MenuItem() {}

    MenuItem(String name, double price) {
        this.name = name;
        this.price = price;
    }

    double getPrice() { return price; }
}

interface MenuItemRepository extends JpaRepository<MenuItem, String> {}

@RestController
class MenuController {
    private final MenuItemRepository repo;

    MenuController(MenuItemRepository repo) {
        this.repo = repo;
    }

    @GetMapping("/menu/price")
    public Double price(@RequestParam String item) {
        return repo.findById(item).map(MenuItem::getPrice).orElse(null);
    }
}
