import java.util.*;

public abstract class HouseBuilder {

    protected House house;

    public void createNewHouse() {
        house = new House();
    }

    public House getHouse() {
        return house;
    }

    public abstract void buildId(int id);

    public abstract void buildModel(String model);

    public abstract void buildType(String type);

    public abstract void buildFloors(int floors);

    public abstract void buildArea(double area);

    public abstract void buildDate(Date date);

    public abstract void buildPrice(double price);
}
