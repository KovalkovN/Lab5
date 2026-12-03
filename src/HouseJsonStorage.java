import java.io.*;
import java.text.*;
import java.util.*;

public class HouseJsonStorage {

    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy");

    public List<House> readFromJson(String filePath) throws Exception {
        List<House> list = new ArrayList<>();
        File file = new File(filePath);
        if (!file.exists()) {
            return list;
        }

        BufferedReader reader = new BufferedReader(new FileReader(file));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            sb.append(line.trim());
        }
        reader.close();

        String content = sb.toString();
        int startIndex = content.indexOf('{');
        while (startIndex != -1) {
            int endIndex = content.indexOf('}', startIndex);
            if (endIndex == -1) {
                break;
            }

            String objStr = content.substring(startIndex + 1, endIndex);

            int id = Integer.parseInt(extractValue(objStr, "id"));
            String model = extractValue(objStr, "model");
            String type = extractValue(objStr, "type");
            int floors = Integer.parseInt(extractValue(objStr, "floors"));
            double area = Double.parseDouble(extractValue(objStr, "area").replace(',', '.'));
            Date date = dateFormat.parse(extractValue(objStr, "buildDate"));
            double price = Double.parseDouble(extractValue(objStr, "price").replace(',', '.'));

            list.add(new House(id, model, type, floors, area, date, price));

            startIndex = content.indexOf('{', endIndex + 1);
        }

        return list;
    }

    public void writeToJson(String filePath, Collection<House> houses) throws Exception {
        File file = new File(filePath);
        if (file.getParentFile() != null) {
            file.getParentFile().mkdirs();
        }

        BufferedWriter writer = new BufferedWriter(new FileWriter(file));
        writer.write("[");
        writer.newLine();

        int count = 0;
        int total = houses.size();

        for (House house : houses) {
            count++;
            writer.write("  {");
            writer.newLine();
            writer.write("    \"id\": " + house.getId() + ",");
            writer.newLine();
            writer.write("    \"model\": \"" + escape(house.getModel()) + "\",");
            writer.newLine();
            writer.write("    \"type\": \"" + escape(house.getType()) + "\",");
            writer.newLine();
            writer.write("    \"floors\": " + house.getFloors() + ",");
            writer.newLine();
            writer.write("    \"area\": " + house.getArea() + ",");
            writer.newLine();
            writer.write("    \"buildDate\": \"" + dateFormat.format(house.getBuildDate()) + "\",");
            writer.newLine();
            writer.write("    \"price\": " + house.getPrice());
            writer.newLine();
            writer.write("  }" + (count < total ? "," : ""));
            writer.newLine();
        }

        writer.write("]");
        writer.newLine();
        writer.close();
    }

    private String extractValue(String jsonObject, String key) {
        String pattern = "\"" + key + "\":";
        int start = jsonObject.indexOf(pattern);
        if (start == -1) {
            return "";
        }
        start += pattern.length();
        while (start < jsonObject.length() && Character.isWhitespace(jsonObject.charAt(start))) {
            start++;
        }

        if (start < jsonObject.length() && jsonObject.charAt(start) == '"') {
            start++;
            int end = jsonObject.indexOf('"', start);
            return jsonObject.substring(start, end);
        } else {
            int end = start;
            while (end < jsonObject.length() && jsonObject.charAt(end) != ',' && jsonObject.charAt(end) != '}') {
                end++;
            }
            return jsonObject.substring(start, end).trim();
        }
    }

    private String escape(String s) {
        return s.replace("\"", "\\\"");
    }
}
