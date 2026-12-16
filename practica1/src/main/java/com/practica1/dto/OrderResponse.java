package com.practica1.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Respuesta al pedido: número de pedido, estado y total calculado por el servidor.
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class OrderResponse {
    private Long orderId;
    private String status;
    private double total;
}