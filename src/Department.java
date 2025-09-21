// src/Department.java
import java.util.ArrayList;
import java.util.List;

public class Department {
    private String name;
    private List<Sensor> sensors;

    public Department(String name) {
        this.name = name;
        this.sensors = new ArrayList<>();
    }

    public String getName() { return name; }

    public void addSensor(Sensor s) { sensors.add(s); }

    public List<Sensor> getSensors() { return sensors; }

    public String getStatus(long currentUnixTime) {
        boolean hasRed = false;
        boolean hasYellow = false;

        for (Sensor s : sensors) {
            long age = currentUnixTime - s.getTimestamp();
            boolean isStale = age > 600;
            boolean badTemp = s.getTemperature() < 2.0 || s.getTemperature() > 8.0;

            if (isStale) hasYellow = true;
            if (badTemp) hasRed = true;
        }

        if (hasRed) return "RED";
        if (hasYellow) return "YELLOW";
        return "GREEN";
    }
}
