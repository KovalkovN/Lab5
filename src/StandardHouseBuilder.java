import java.util.*;

public class StandardHouseBuilder extends HouseBuilder {

    @Override
    public void buildId(int id) {
        house.setId(id);
    }

    @Override
    public void buildModel(String model) {
        house.setModel(model);
    }

    @Override
    public void buildType(String type) {
        house.setType(type);
    }

    @Override
    public void buildFloors(int floors) {
        house.setFloors(floors);
    }

    @Override
    public void buildArea(double area) {
        house.setArea(area);
    }

    @Override
    public void buildDate(Date date) {
        house.setBuildDate(date);
    }

    @Override
    public void buildPrice(double price) {
        house.setPrice(price);
    }
}
