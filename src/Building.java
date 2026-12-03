import java.util.*;

public abstract class Building {

    private int id;
    private String model;
    private String type;
    private int floors;
    private double area;
    private Date buildDate;
    private double price;

    public Building() {
    }

    public Building(int id, String model, String type, int floors, double area, Date buildDate, double price) {
        this.id = id;
        this.model = model;
        this.type = type;
        this.floors = floors;
        this.area = area;
        this.buildDate = buildDate;
        this.price = price;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public int getFloors() {
        return floors;
    }

    public void setFloors(int floors) {
        this.floors = floors;
    }

    public double getArea() {
        return area;
    }

    public void setArea(double area) {
        this.area = area;
    }

    public Date getBuildDate() {
        return buildDate;
    }

    public void setBuildDate(Date buildDate) {
        this.buildDate = buildDate;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public abstract String getCategory();
}
