package es.ugr.dss.dssshop.model;

// Respuesta de Spring
public class OrderResponse {
    private Long orderId;
    private String status;
    private double total;

    public Long getOrderId() { return orderId; }
    public String getStatus() { return status; }
    public double getTotal() { return total; }
}