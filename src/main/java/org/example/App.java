package org.example;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class App {
    public static void main(String[] args) {
        // args[0] = "servidor" ou "cliente"
        // args[1] = IP do servidor (só no modo cliente)
        SpringApplication.run(App.class, args);
    }
}
