import java.io.*;
import java.text.*;
import java.util.*;
import javax.xml.parsers.*;
import javax.xml.transform.*;
import javax.xml.transform.dom.*;
import javax.xml.transform.stream.*;
import org.w3c.dom.*;

public class HouseXmlStorage {

    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy");

    public List<House> readFromXml(String filePath) throws Exception {
        List<House> list = new ArrayList<>();
        File file = new File(filePath);
        if (!file.exists()) {
            return list;
        }

        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document doc = builder.parse(file);
        doc.getDocumentElement().normalize();

        NodeList nodeList = doc.getElementsByTagName("house");
        for (int i = 0; i < nodeList.getLength(); i++) {
            Node node = nodeList.item(i);
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element element = (Element) node;

                int id = Integer.parseInt(element.getElementsByTagName("id").item(0).getTextContent());
                String model = element.getElementsByTagName("model").item(0).getTextContent();
                String type = element.getElementsByTagName("type").item(0).getTextContent();
                int floors = Integer.parseInt(element.getElementsByTagName("floors").item(0).getTextContent());
                double area = Double.parseDouble(element.getElementsByTagName("area").item(0).getTextContent().replace(',', '.'));
                Date date = dateFormat.parse(element.getElementsByTagName("buildDate").item(0).getTextContent());
                double price = Double.parseDouble(element.getElementsByTagName("price").item(0).getTextContent().replace(',', '.'));

                list.add(new House(id, model, type, floors, area, date, price));
            }
        }
        return list;
    }

    public void writeToXml(String filePath, Collection<House> houses) throws Exception {
        File file = new File(filePath);
        if (file.getParentFile() != null) {
            file.getParentFile().mkdirs();
        }

        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document doc = builder.newDocument();

        Element root = doc.createElement("houses");
        doc.appendChild(root);

        for (House house : houses) {
            Element houseElem = doc.createElement("house");

            Element id = doc.createElement("id");
            id.setTextContent(String.valueOf(house.getId()));
            houseElem.appendChild(id);

            Element model = doc.createElement("model");
            model.setTextContent(house.getModel());
            houseElem.appendChild(model);

            Element type = doc.createElement("type");
            type.setTextContent(house.getType());
            houseElem.appendChild(type);

            Element floors = doc.createElement("floors");
            floors.setTextContent(String.valueOf(house.getFloors()));
            houseElem.appendChild(floors);

            Element area = doc.createElement("area");
            area.setTextContent(String.valueOf(house.getArea()));
            houseElem.appendChild(area);

            Element buildDate = doc.createElement("buildDate");
            buildDate.setTextContent(dateFormat.format(house.getBuildDate()));
            houseElem.appendChild(buildDate);

            Element price = doc.createElement("price");
            price.setTextContent(String.valueOf(house.getPrice()));
            houseElem.appendChild(price);

            root.appendChild(houseElem);
        }

        TransformerFactory transformerFactory = TransformerFactory.newInstance();
        Transformer transformer = transformerFactory.newTransformer();
        transformer.setOutputProperty(OutputKeys.INDENT, "yes");
        transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "4");

        DOMSource source = new DOMSource(doc);
        StreamResult result = new StreamResult(file);
        transformer.transform(source, result);
    }
}
