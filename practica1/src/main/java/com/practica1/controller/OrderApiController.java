package com.practica1.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.practica1.dto.OrderRequest;
import com.practica1.dto.OrderResponse;
import com.practica1.service.OrderService;

// API de pedidos. Recibe la petición y delega en el servicio
@RestController
@RequestMapping("/api/orders")
public class OrderApiController {

    private final OrderService orderService;

    public OrderApiController(OrderService orderService) {
        this.orderService = orderService;
    }

    // POST /api/orders con el JSON del pedido en el cuerpo
    @PostMapping
    public OrderResponse checkout(@RequestBody OrderRequest request) {
        return orderService.checkout(request);
    }
}