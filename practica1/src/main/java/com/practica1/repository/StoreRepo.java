package com.practica1.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.practica1.model.Store;

// Acceso a la tabla de tiendas
public interface StoreRepo extends JpaRepository<Store, Long> {

}
