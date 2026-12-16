package es.ugr.dss.dssshop.model;

// Representa un producto del catálogo
public class Product {

    private Long id;
    private String name;
    private double price;

    // Getters
    public Long getId() { return id; }
    public String getName() { return name; }
    public double getPrice() { return price; }
}