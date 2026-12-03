import java.util.*;

public class DatabaseManager {

    private static DatabaseManager instance;

    private HouseListStorage listStorage;
    private HouseMapStorage mapStorage;
    private HouseFileStorage fileStorage;
    private HouseXmlStorage xmlStorage;
    private HouseJsonStorage jsonStorage;

    private String txtPath = "data/houses.txt";
    private String logPath = "data/errors.log";
    private String xmlPath = "data/houses.xml";
    private String jsonPath = "data/houses.json";
    private String zipPath = "data/houses.zip";

    private DatabaseManager() {
        listStorage = new HouseListStorage();
        mapStorage = new HouseMapStorage();
        fileStorage = new HouseFileStorage();
        xmlStorage = new HouseXmlStorage();
        jsonStorage = new HouseJsonStorage();
    }

    public static DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    public HouseListStorage getListStorage() {
        return listStorage;
    }

    public HouseMapStorage getMapStorage() {
        return mapStorage;
    }

    public String getTxtPath() {
        return txtPath;
    }

    public String getLogPath() {
        return logPath;
    }

    public String getXmlPath() {
        return xmlPath;
    }

    public String getJsonPath() {
        return jsonPath;
    }

    public String getZipPath() {
        return zipPath;
    }

    public void loadFromTxt() throws Exception {
        List<House> loaded = fileStorage.readFromFile(txtPath, logPath);
        replaceData(loaded);
    }

    public void saveToTxt() throws Exception {
        fileStorage.writeToFile(txtPath, listStorage.getAll());
    }

    public void saveAllFormats() throws Exception {
        fileStorage.writeToFile(txtPath, listStorage.getAll());
        xmlStorage.writeToXml(xmlPath, listStorage.getAll());
        jsonStorage.writeToJson(jsonPath, listStorage.getAll());
    }

    public int loadFromXml() throws Exception {
        List<House> loaded = xmlStorage.readFromXml(xmlPath);
        replaceData(loaded);
        return loaded.size();
    }

    public int loadFromJson() throws Exception {
        List<House> loaded = jsonStorage.readFromJson(jsonPath);
        replaceData(loaded);
        return loaded.size();
    }

    private void replaceData(List<House> loaded) {
        listStorage.clear();
        mapStorage.clear();
        for (House h : loaded) {
            listStorage.add(h);
            mapStorage.add(h);
        }
    }
}
