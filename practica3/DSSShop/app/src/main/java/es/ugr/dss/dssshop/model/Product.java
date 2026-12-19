package es.ugr.dss.dssshop.model;

// Representa un producto del catálogo
public class Product {

    private Long id;
    private String name;
    private double price;

    //Constructores
    public Product() { }

    public Product(String name, double price) {
        this.name = name;
        this.price = price;
    }

    // Getters
    public Long getId() { return id; }
    public String getName() { return name; }
    public double getPrice() { return price; }
}