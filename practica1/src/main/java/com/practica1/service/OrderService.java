package com.practica1.service;

import java.util.concurrent.atomic.AtomicLong;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.practica1.dto.OrderItem;
import com.practica1.dto.OrderRequest;
import com.practica1.dto.OrderResponse;
import com.practica1.model.Product;
import com.practica1.repository.ProductRepo;

// Lógica del checkout: valida el pedido y calcula el total con los precios de la bd
@Service
public class OrderService {

    private final ProductRepo productRepo;

    // Contador de números de pedido
    private final AtomicLong nextOrderId = new AtomicLong(1);

    // Spring inyecta el repositorio automáticamente (inyección por constructor)
    public OrderService(ProductRepo productRepo) {
        this.productRepo = productRepo;
    }

    public OrderResponse checkout(OrderRequest request) {
        
    	// Pedido vacío 
        if (request == null || request.getItems() == null || request.getItems().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The order is empty");
        }

        double total = 0;
        for (OrderItem item : request.getItems()) {
            if (item.getQuantity() <= 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Invalid quantity for product " + item.getProductId());
            }
            // Si el producto no existe
            Product product = productRepo.findById(item.getProductId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                            "Product not found: " + item.getProductId()));

            total += product.getPrice() * item.getQuantity();
        }

        // Redondea a 2 decimales
        total = Math.round(total * 100.0) / 100.0;

        return new OrderResponse(nextOrderId.getAndIncrement(), "CONFIRMED", total);
    }
}