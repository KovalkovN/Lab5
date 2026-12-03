import java.util.*;

public class CottageHouseBuilder extends HouseBuilder {

    @Override
    public void buildId(int id) {
        house.setId(id);
    }

    @Override
    public void buildModel(String model) {
        house.setModel("Типовой коттедж");
    }

    @Override
    public void buildType(String type) {
        house.setType("Коттедж");
    }

    @Override
    public void buildFloors(int floors) {
        house.setFloors(2);
    }

    @Override
    public void buildArea(double area) {
        house.setArea(140.0);
    }

    @Override
    public void buildDate(Date date) {
        house.setBuildDate(date);
    }

    @Override
    public void buildPrice(double price) {
        house.setPrice(115000.0);
    }
}
