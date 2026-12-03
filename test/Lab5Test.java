import java.io.*;
import java.text.*;
import java.util.*;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

public class Lab5Test {

    private SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");

    @Test
    void testParallelSaveAndReadXmlJsonInThreads() throws Exception {
        FileThreadHelper helper = new FileThreadHelper();
        String xmlPath = "data/test_thread_houses.xml";
        String jsonPath = "data/test_thread_houses.json";

        Date d = sdf.parse("15.07.2024");
        List<House> houses = List.of(
                new House(1, "Альпы", "Шале", 2, 120.0, d, 95000.0),
                new House(2, "Урбан", "Таунхаус", 3, 210.0, d, 185000.0)
        );

        helper.saveXmlAndJsonParallel(houses, xmlPath, jsonPath);

        assertTrue(new File(xmlPath).exists());
        assertTrue(new File(jsonPath).exists());

        List<House> fromXml = helper.readXmlInThread(xmlPath);
        List<House> fromJson = helper.readJsonInThread(jsonPath);

        assertEquals(2, fromXml.size());
        assertEquals(2, fromJson.size());
        assertEquals("Альпы", fromXml.get(0).getModel());
        assertEquals("Урбан", fromJson.get(1).getModel());
    }

    @Test
    void testSingletonAndBuilderIntegration() throws Exception {
        DatabaseManager db1 = DatabaseManager.getInstance();
        DatabaseManager db2 = DatabaseManager.getInstance();
        assertSame(db1, db2);

        HouseDirector director = new HouseDirector();
        Date d = sdf.parse("01.09.2024");
        House cottage = director.buildPresetHouse(new CottageHouseBuilder(), 77, d);

        assertEquals(77, cottage.getId());
        assertEquals("Типовой коттедж", cottage.getModel());
        assertEquals(115000.0, cottage.getPrice());
    }

    @Test
    void testStorageCrudAndSorting() throws Exception {
        HouseListStorage listStorage = new HouseListStorage();
        Date d = sdf.parse("10.10.2023");

        listStorage.add(new House(1, "B", "Коттедж", 2, 100.0, d, 200000.0));
        listStorage.add(new House(2, "A", "Сруб", 1, 60.0, d, 50000.0));

        listStorage.sort((h1, h2) -> Double.compare(h1.getPrice(), h2.getPrice()));
        assertEquals(50000.0, listStorage.getList().get(0).getPrice());

        assertTrue(listStorage.remove(2));
        assertEquals(1, listStorage.size());
    }
}
