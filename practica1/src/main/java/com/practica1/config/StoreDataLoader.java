package com.practica1.config;

import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.practica1.model.Store;
import com.practica1.repository.StoreRepo;


// Se ejecuta automáticamente al arrancar Spring.
@Component
public class StoreDataLoader implements CommandLineRunner {

    private final StoreRepo storeRepo;

    public StoreDataLoader(StoreRepo storeRepo) {
        this.storeRepo = storeRepo;
    }

    @Override
    public void run(String... args) {
    	
    	// Si no hay tiendas, crea cuatro tiendas por defecto.
        if (storeRepo.count() == 0) {
            storeRepo.saveAll(List.of(
                new Store(null, "DSSShop Centro",   "Puerta Real, Granada",              37.1733, -3.5995),
                new Store(null, "DSSShop Albaicín", "Plaza Larga, Granada",              37.1820, -3.5925),
                new Store(null, "DSSShop ETSIIT",   "Campus de Aynadamar, Granada",      37.1971, -3.6243),
                new Store(null, "DSSShop Zaidín",   "Palacio de Congresos, Granada",     37.1655, -3.5958)
            ));
        }
    }
}