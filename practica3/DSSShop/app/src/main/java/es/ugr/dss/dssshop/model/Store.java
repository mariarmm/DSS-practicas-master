package es.ugr.dss.dssshop.model;

// Tienda con el formato con el que la envia Spring en GET /api/stores
public class Store {

    private Long id;
    private String name;
    private String address;
    private double latitude;
    private double longitude;

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getAddress() { return address; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
}