import java.util.*;

public class HouseDirector {

    public House buildCustomHouse(HouseBuilder builder, int id, String model, String type,
                                  int floors, double area, Date date, double price) {
        builder.createNewHouse();
        builder.buildId(id);
        builder.buildModel(model);
        builder.buildType(type);
        builder.buildFloors(floors);
        builder.buildArea(area);
        builder.buildDate(date);
        builder.buildPrice(price);
        return builder.getHouse();
    }

    public House buildPresetHouse(HouseBuilder builder, int id, Date date) {
        builder.createNewHouse();
        builder.buildId(id);
        builder.buildModel("");
        builder.buildType("");
        builder.buildFloors(0);
        builder.buildArea(0);
        builder.buildDate(date);
        builder.buildPrice(0);
        return builder.getHouse();
    }
}
