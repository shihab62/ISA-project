package com.shahjahansadik.earthquake.model;

public class Earth_quake_model_class {

    private String id;
   private double magnitude;
   private String place;
   private String time;
   private double longitude;
   private double latitude;
   private double depth;


    public Earth_quake_model_class(String id,double magnitude, String place, String time,double longitude,double latitude,double depth) {
        this.id = id;
        this.magnitude = magnitude;
        this.place = place;
        this.time = time;
        this.longitude = longitude;
        this.latitude = latitude;
        this.depth = depth;
    }


    public double getMagnitude() {
        return magnitude;
    }

    public String getPlace() {
        return place;
    }

    public String getTime() {
        return time;
    }

    public double getLongitude() {
        return longitude;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getDepth() {
        return depth;
    }

    public String getId() {
        return id;
    }
}
