// src/Sensor.java
public class Sensor {
    private String sensorId;
    private double temperature;
    private int batteryLevel;
    private long timestamp;
    private String department;

    public Sensor(String sensorId, double temperature, int batteryLevel, long timestamp, String department) {
        this.sensorId = sensorId;
        this.temperature = temperature;
        this.batteryLevel = batteryLevel;
        this.timestamp = timestamp;
        this.department = department;
    }

    public String getSensorId() { return sensorId; }
    public double getTemperature() { return temperature; }
    public int getBatteryLevel() { return batteryLevel; }
    public long getTimestamp() { return timestamp; }
    public String getDepartment() { return department; }
}
