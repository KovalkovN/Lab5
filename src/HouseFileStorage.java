import java.io.*;
import java.text.*;
import java.util.*;

public class HouseFileStorage {

    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy");

    public List<House> readFromFile(String filePath, String logFilePath) throws IOException {
        List<House> list = new ArrayList<>();
        File file = new File(filePath);
        if (!file.exists()) {
            return list;
        }

        File logFile = new File(logFilePath);
        if (logFile.getParentFile() != null) {
            logFile.getParentFile().mkdirs();
        }

        dateFormat.setLenient(false);

        BufferedReader reader = new BufferedReader(new FileReader(file));
        BufferedWriter logWriter = new BufferedWriter(new FileWriter(logFile, true));

        String line;
        int lineNumber = 0;

        while ((line = reader.readLine()) != null) {
            lineNumber++;
            line = line.trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }

            String[] parts = line.split(";");
            if (parts.length < 7) {
                logWriter.write("Строка " + lineNumber + ": Недостаточно полей -> " + line);
                logWriter.newLine();
                continue;
            }

            try {
                int id = Integer.parseInt(parts[0].trim());
                String model = parts[1].trim();
                String type = parts[2].trim();
                int floors = Integer.parseInt(parts[3].trim());
                double area = Double.parseDouble(parts[4].trim().replace(',', '.'));
                Date date = dateFormat.parse(parts[5].trim());
                double price = Double.parseDouble(parts[6].trim().replace(',', '.'));

                if (id <= 0 || floors <= 0 || area <= 0 || price < 0) {
                    logWriter.write("Строка " + lineNumber + ": Некорректные числовые значения -> " + line);
                    logWriter.newLine();
                    continue;
                }

                House house = new House(id, model, type, floors, area, date, price);
                list.add(house);
            } catch (Exception e) {
                logWriter.write("Строка " + lineNumber + ": Ошибка формата (" + e.getMessage() + ") -> " + line);
                logWriter.newLine();
            }
        }

        reader.close();
        logWriter.close();
        return list;
    }

    public void writeToFile(String filePath, Collection<House> houses) throws IOException {
        File file = new File(filePath);
        if (file.getParentFile() != null) {
            file.getParentFile().mkdirs();
        }

        BufferedWriter writer = new BufferedWriter(new FileWriter(file));
        for (House house : houses) {
            String dateStr = dateFormat.format(house.getBuildDate());
            String line = String.format(java.util.Locale.US, "%d;%s;%s;%d;%.2f;%s;%.2f",
                    house.getId(),
                    house.getModel(),
                    house.getType(),
                    house.getFloors(),
                    house.getArea(),
                    dateStr,
                    house.getPrice());
            writer.write(line);
            writer.newLine();
        }
        writer.close();
    }
}
