// src/XMLReader.java
import javax.xml.parsers.*;
import org.w3c.dom.*;
import java.io.*;
import java.util.*;

public class XMLReader {

    public static List<Sensor> readSensors(String filePath) {
        List<Sensor> sensors = new ArrayList<>();

        try {
            File file = new File(filePath);
            if (!file.exists()) {
                System.out.println("File not found: " + filePath);
                return sensors;
            }

            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(file);

            NodeList nodeList = doc.getElementsByTagName("sensor");

            for (int i = 0; i < nodeList.getLength(); i++) {
                Element e = (Element) nodeList.item(i);

                String id = getText(e, "id");
                double temperature = Double.parseDouble(getText(e, "temperature"));
                int battery = Integer.parseInt(getText(e, "battery"));
                long timestamp = Long.parseLong(getText(e, "timestamp"));
                String department = getText(e, "department");

                sensors.add(new Sensor(id, temperature, battery, timestamp, department));
            }
        } catch (Exception e) {
            System.out.println("Error reading XML: " + e.getMessage());
        }

        return sensors;
    }

    public static Map<String, List<Sensor>> readHistory(String folderPath) {
        Map<String, List<Sensor>> history = new HashMap<>();
        File folder = new File(folderPath);

        File[] files = folder.listFiles((dir, name) -> name.endsWith(".xml"));
        if (files == null) {
            System.out.println("No XML files found in folder: " + folderPath);
            return history;
        }

        for (File file : files) {
            List<Sensor> sensors = readSensors(file.getPath());
            for (Sensor s : sensors) {
                history.putIfAbsent(s.getSensorId(), new ArrayList<>());
                history.get(s.getSensorId()).add(s);
            }
        }

        return history;
    }

    private static String getText(Element parent, String tag) {
        NodeList list = parent.getElementsByTagName(tag);
        if (list.getLength() == 0) return "";
        return list.item(0).getTextContent();
    }
}
