package com.practica1.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.practica1.model.Store;
import com.practica1.repository.StoreRepo;

// API pública de tiendas
@RestController
public class StoreRestController {

    private final StoreRepo storeRepo;

    public StoreRestController(StoreRepo storeRepo) {
        this.storeRepo = storeRepo;
    }

    // Devuelve todas las tiendas registradas en formato JSON
    @GetMapping("/api/stores")
    public List<Store> getStores() {
        return storeRepo.findAll();
    }
}