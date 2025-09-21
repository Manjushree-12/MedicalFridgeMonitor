import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.scene.control.Tooltip;

import java.util.*;

public class DashboardGUI extends Application {

    @Override
    public void start(Stage primaryStage) {
        String filePath = "data/sample1.xml";
        List<Sensor> sensors = XMLReader.readSensors(filePath);
        Map<String, List<Sensor>> sensorHistory = XMLReader.readHistory("data");

        long currentTime = System.currentTimeMillis() / 1000L;

        Map<String, Department> deptMap = new HashMap<>();
        for (Sensor s : sensors) {
            String dept = s.getDepartment();
            deptMap.putIfAbsent(dept, new Department(dept));
            deptMap.get(dept).addSensor(s);
        }

        Label header = new Label("🏥 Medical Fridge Monitor");
        header.setFont(Font.font("Segoe UI", 26));
        header.setTextFill(Color.web("#2c3e50"));
        header.setAlignment(Pos.CENTER);

        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(20);
        grid.setAlignment(Pos.CENTER);

        int col = 0, row = 0;
        for (Map.Entry<String, Department> entry : deptMap.entrySet()) {
            String dept = entry.getKey();
            String status = entry.getValue().getStatus(currentTime).trim();

            Label label = new Label(getIcon(dept) + " " + dept);
            label.setFont(Font.font("Segoe UI", 18));
            label.setTextFill(Color.WHITE);
            label.setMinSize(200, 100);
            label.setAlignment(Pos.CENTER);
            label.setStyle("-fx-font-weight: bold; -fx-background-radius: 12; -fx-border-radius: 12; -fx-effect: dropshadow(gaussian, black, 5, 0.5, 1, 1);");

            switch (status.toUpperCase()) {
                case "GREEN": label.setStyle(label.getStyle() + "-fx-background-color: #2ecc71;"); break;
                case "YELLOW": label.setStyle(label.getStyle() + "-fx-background-color: #f1c40f;"); break;
                case "RED": label.setStyle(label.getStyle() + "-fx-background-color: #e74c3c;"); break;
                default: label.setStyle(label.getStyle() + "-fx-background-color: gray;");
            }

            // ✅ Properly closed mouse click lambda
            label.setOnMouseClicked(e -> {
                DepartmentDetailGUI.show(dept, entry.getValue(), currentTime, sensorHistory);
            });

            label.setTooltip(new Tooltip("Click to view sensor details"));

            grid.add(label, col, row);
            col++;
            if (col > 1) {
                col = 0;
                row++;
            }
        }

        VBox root = new VBox(20, header, grid);
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-background-color: #f4f4f4; -fx-padding: 30;");

        Scene scene = new Scene(root, 600, 500);
        primaryStage.setTitle("Hospital Fridge Monitor");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private String getIcon(String dept) {
        return switch (dept.toLowerCase()) {
            case "emergency" -> "🚑";
            case "pharmacy" -> "💊";
            case "lab" -> "🧪";
            default -> "🏬";
        };
    }

    public static void main(String[] args) {
        launch(args);
    }
}
