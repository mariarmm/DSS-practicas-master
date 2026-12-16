package es.ugr.dss.dssshop.model;

import java.util.List;

// Cuerpo del POST /api/orders
public class OrderRequest {
    private List<OrderItem> items;

    public OrderRequest(List<OrderItem> items) {
        this.items = items;
    }

    public List<OrderItem> getItems() { return items; }
}