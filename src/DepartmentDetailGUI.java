// src/DepartmentDetailGUI.java
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.stage.Stage;
import javafx.scene.control.ScrollPane;

import java.text.SimpleDateFormat;
import java.util.*;

public class DepartmentDetailGUI {
    public static void show(String departmentName, Department department, long currentTime, Map<String, List<Sensor>> sensorHistory) {
        Stage detailStage = new Stage();
        detailStage.setTitle("Details - " + departmentName);

        VBox layout = new VBox(20);
        layout.setStyle("-fx-padding: 20;");

        for (Sensor sensor : department.getSensors()) {
            String status = getSensorStatus(sensor, currentTime);

            Label label = new Label(
                "Sensor ID: " + sensor.getSensorId() +
                "\nTemp: " + sensor.getTemperature() + " °C" +
                "\nBattery: " + sensor.getBatteryLevel() + "%" +
                "\nLast Update: " + formatTimestamp(sensor.getTimestamp()) +
                "\nStatus: " + status
            );
            label.setStyle("-fx-border-color: black; -fx-padding: 10;");
            layout.getChildren().add(label);

            NumberAxis xAxis = new NumberAxis();
            xAxis.setLabel("Timestamp");

            NumberAxis yAxis = new NumberAxis(0, 12, 1);
            yAxis.setLabel("Temperature (°C)");

            LineChart<Number, Number> chart = new LineChart<>(xAxis, yAxis);
            chart.setPrefHeight(250);
            chart.setTitle("Sensor Temperature Trend: " + sensor.getSensorId());

            XYChart.Series<Number, Number> series = new XYChart.Series<>();
            series.setName("Temperature");

            List<Sensor> historyList = sensorHistory.get(sensor.getSensorId());
            if (historyList != null) {
                historyList.sort(Comparator.comparingLong(Sensor::getTimestamp));
                for (Sensor s : historyList) {
                    series.getData().add(new XYChart.Data<>(s.getTimestamp(), s.getTemperature()));
                }
            }

            chart.getData().add(series);
            layout.getChildren().add(chart);
        }

        ScrollPane scrollPane = new ScrollPane(layout);
        scrollPane.setFitToWidth(true);

        Scene scene = new Scene(scrollPane, 500, 600);
        detailStage.setScene(scene);
        detailStage.show();
    }

    private static String getSensorStatus(Sensor sensor, long currentTime) {
        if (currentTime - sensor.getTimestamp() > 600) return "YELLOW (Outdated)";
        if (sensor.getTemperature() < 2.0 || sensor.getTemperature() > 8.0) return "RED (Temperature)";
        return "GREEN";
    }

    private static String formatTimestamp(long unix) {
        Date date = new Date(unix * 1000);
        return new SimpleDateFormat("dd MMM yyyy, hh:mm a").format(date);
    }
}
