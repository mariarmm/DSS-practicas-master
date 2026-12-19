package es.ugr.dss.dssshop.model;

import java.util.List;

// Respuesta de OSRM (formato GeoJSON)
public class RouteResponse {

    private String code;          // "Ok" si encontró ruta, "NoRoute" si no
    private List<Route> routes;

    public String getCode() { return code; }
    public List<Route> getRoutes() { return routes; }

    public static class Route {
        private double distance;  // metros
        private double duration;  // segundos
        private Geometry geometry;

        public double getDistance() { return distance; }
        public double getDuration() { return duration; }
        public Geometry getGeometry() { return geometry; }
    }

    public static class Geometry {
        private List<List<Double>> coordinates;  // [[longitud, latitud], ...]

        public List<List<Double>> getCoordinates() { return coordinates; }
    }
}