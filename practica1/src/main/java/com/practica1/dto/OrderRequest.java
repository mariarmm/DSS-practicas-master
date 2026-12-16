package com.practica1.dto;

import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Petición de pedido que envía Android: la lista de líneas del carrito.
@Getter @Setter @NoArgsConstructor
public class OrderRequest {
    private List<OrderItem> items;
}