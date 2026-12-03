import java.text.*;
import java.util.*;

public class House extends Building {

    public House() {
        super();
    }

    public House(int id, String model, String type, int floors, double area, Date buildDate, double price) {
        super(id, model, type, floors, area, buildDate, price);
    }

    @Override
    public String getCategory() {
        return "Жилой дом";
    }

    @Override
    public String toString() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");
        String dateStr = getBuildDate() != null ? sdf.format(getBuildDate()) : "не указана";
        return String.format(java.util.Locale.US, "Дом [id=%d, модель=%s, тип=%s, этажей=%d, площадь=%.1f, дата=%s, цена=%.2f]",
                getId(), getModel(), getType(), getFloors(), getArea(), dateStr, getPrice());
    }
}
