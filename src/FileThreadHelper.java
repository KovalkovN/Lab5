import java.util.*;

public class FileThreadHelper {

    public void saveXmlAndJsonParallel(Collection<House> houses, String xmlPath, String jsonPath) throws InterruptedException {
        Thread xmlThread = new Thread(() -> {
            try {
                HouseXmlStorage xmlStorage = new HouseXmlStorage();
                xmlStorage.writeToXml(xmlPath, houses);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });

        Thread jsonThread = new Thread(() -> {
            try {
                HouseJsonStorage jsonStorage = new HouseJsonStorage();
                jsonStorage.writeToJson(jsonPath, houses);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });

        xmlThread.start();
        jsonThread.start();

        xmlThread.join();
        jsonThread.join();
    }

    public List<House> readXmlInThread(String xmlPath) throws InterruptedException {
        List<House> result = new ArrayList<>();
        Thread thread = new Thread(() -> {
            try {
                HouseXmlStorage xmlStorage = new HouseXmlStorage();
                result.addAll(xmlStorage.readFromXml(xmlPath));
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
        thread.start();
        thread.join();
        return result;
    }

    public List<House> readJsonInThread(String jsonPath) throws InterruptedException {
        List<House> result = new ArrayList<>();
        Thread thread = new Thread(() -> {
            try {
                HouseJsonStorage jsonStorage = new HouseJsonStorage();
                result.addAll(jsonStorage.readFromJson(jsonPath));
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
        thread.start();
        thread.join();
        return result;
    }
}
