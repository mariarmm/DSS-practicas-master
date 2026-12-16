package com.practica1.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Una línea del pedido: qué producto y cuántas unidades.
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class OrderItem {
    private Long productId;
    private int quantity;
}