package es.ugr.dss.dssshop.model;

// Una línea del pedido que se envía a Spring: producto y cantidad.
public class OrderItem {
    private Long productId;
    private int quantity;

    public OrderItem(Long productId, int quantity) {
        this.productId = productId;
        this.quantity = quantity;
    }

    public Long getProductId() { return productId; }
    public int getQuantity() { return quantity; }
}