package com.sems.controller;

import com.sems.dao.EquipmentDAO;
import com.sems.dao.MaintenanceDAO;
import com.sems.dao.ReportDAO;
import com.sems.dao.RequestDAO;
import com.sems.model.EquipmentRequest;
import com.sems.model.MaintenanceRecord;
import com.sems.util.AlertHelper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

public class ReportController {

    @FXML
    private ComboBox<String> reportTypeCombo;

    @FXML
    private DatePicker startDatePicker;

    @FXML
    private DatePicker endDatePicker;

    @FXML
    private Button generateButton;

    @FXML
    private Button exportButton;

    @FXML
    private TableView<Object[]> reportTable;

    @FXML
    private TableColumn<Object[], Object> reportCol1;

    @FXML
    private TableColumn<Object[], Object> reportCol2;

    @FXML
    private TableColumn<Object[], Object> reportCol3;

    @FXML
    private TableColumn<Object[], Object> reportCol4;

    @FXML
    private TableColumn<Object[], Object> reportCol5;

    private ReportDAO reportDAO;
    private ObservableList<Object[]> reportData;
    private List<String> currentColumnHeaders;
    private List<Object[]> currentData;

    @FXML
    public void initialize() {
        reportDAO = new ReportDAO();
        reportData = FXCollections.observableArrayList();
        currentColumnHeaders = FXCollections.observableArrayList();
        currentData = FXCollections.observableArrayList();

        reportTypeCombo.getItems().addAll(
            "Equipment Inventory",
            "Equipment Requests",
            "Maintenance Records",
            "User Activity",
            "Low Stock Report"
        );

        setupTableColumns();
        startDatePicker.setValue(LocalDate.now().minusMonths(1));
        endDatePicker.setValue(LocalDate.now());
    }

    private void setupTableColumns() {
        reportCol1.setCellValueFactory(cellData -> new javafx.beans.property.SimpleObjectProperty<>(cellData.getValue()[0]));
        reportCol2.setCellValueFactory(cellData -> new javafx.beans.property.SimpleObjectProperty<>(cellData.getValue()[1]));
        reportCol3.setCellValueFactory(cellData -> new javafx.beans.property.SimpleObjectProperty<>(cellData.getValue()[2]));
        reportCol4.setCellValueFactory(cellData -> new javafx.beans.property.SimpleObjectProperty<>(cellData.getValue()[3]));
        reportCol5.setCellValueFactory(cellData -> new javafx.beans.property.SimpleObjectProperty<>(cellData.getValue()[4]));
    }

    @FXML
    private void handleGenerate() {
        String reportType = reportTypeCombo.getValue();
        if (reportType == null) {
            AlertHelper.showWarning("No Report Type", "Please select a report type.");
            return;
        }

        try {
            currentData.clear();

            switch (reportType) {
                case "Equipment Inventory":
                    generateEquipmentReport();
                    break;
                case "Equipment Requests":
                    generateRequestReport();
                    break;
                case "Maintenance Records":
                    generateMaintenanceReport();
                    break;
                case "User Activity":
                    generateUserActivityReport();
                    break;
                case "Low Stock Report":
                    generateLowStockReport();
                    break;
                default:
                    AlertHelper.showWarning("Unknown Report", "Selected report type is not supported.");
                    return;
            }

            reportData.setAll(currentData);
            reportTable.setItems(reportData);

            if (currentData.isEmpty()) {
                AlertHelper.showInfo("No Data", "No data found for the selected report criteria.");
            } else {
                AlertHelper.showSuccess("Report Generated", "Report generated with " + currentData.size() + " records.");
            }
        } catch (Exception e) {
            AlertHelper.showError("Error", "Failed to generate report: " + e.getMessage());
        }
    }

    private void generateEquipmentReport() {
        currentColumnHeaders = List.of("ID", "Name", "Category", "Total Qty", "Available Qty", "Condition", "Location", "");
        setColumnHeaders();
        List<Object[]> data = reportDAO.getEquipmentReport();
        currentData.clear();
        currentData.addAll(data);
    }

    private void generateRequestReport() {
        currentColumnHeaders = List.of("ID", "User", "Equipment", "Quantity", "Purpose", "Request Date", "Return Date", "Status");
        setColumnHeaders();
        String startDate = startDatePicker.getValue() != null ? startDatePicker.getValue().toString() : "2000-01-01";
        String endDate = endDatePicker.getValue() != null ? endDatePicker.getValue().toString() : "2099-12-31";
        List<Object[]> data = reportDAO.getRequestReport(startDate, endDate);
        currentData.clear();
        currentData.addAll(data);
    }

    private void generateMaintenanceReport() {
        currentColumnHeaders = List.of("ID", "Equipment", "Issue", "Status", "Reported Date", "Completed Date", "Cost", "Notes");
        setColumnHeaders();
        String startDate = startDatePicker.getValue() != null ? startDatePicker.getValue().toString() : "2000-01-01";
        String endDate = endDatePicker.getValue() != null ? endDatePicker.getValue().toString() : "2099-12-31";
        List<Object[]> data = reportDAO.getMaintenanceReport(startDate, endDate);
        currentData.clear();
        currentData.addAll(data);
    }

    private void generateUserActivityReport() {
        currentColumnHeaders = List.of("ID", "User", "Action", "Entity Type", "Details", "Timestamp", "", "");
        setColumnHeaders();
        String startDate = startDatePicker.getValue() != null ? startDatePicker.getValue().toString() : "2000-01-01";
        String endDate = endDatePicker.getValue() != null ? endDatePicker.getValue().toString() : "2099-12-31";
        List<Object[]> data = reportDAO.getUserActivityReport(startDate, endDate);
        currentData.clear();
        currentData.addAll(data);
    }

    private void generateLowStockReport() {
        currentColumnHeaders = List.of("ID", "Name", "Category", "Available", "Total", "Condition", "Location", "");
        setColumnHeaders();
        List<Object[]> data = reportDAO.getLowStockReport(5);
        currentData.clear();
        currentData.addAll(data);
    }

    private void setColumnHeaders() {
        if (currentColumnHeaders.size() > 0) reportCol1.setText(currentColumnHeaders.get(0));
        if (currentColumnHeaders.size() > 1) reportCol2.setText(currentColumnHeaders.get(1));
        if (currentColumnHeaders.size() > 2) reportCol3.setText(currentColumnHeaders.get(2));
        if (currentColumnHeaders.size() > 3) reportCol4.setText(currentColumnHeaders.get(3));
        if (currentColumnHeaders.size() > 4) reportCol5.setText(currentColumnHeaders.get(4));
    }

    @FXML
    private void handleExport() {
        if (currentData.isEmpty()) {
            AlertHelper.showWarning("No Data", "Generate a report first before exporting.");
            return;
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Export Report as CSV");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files", "*.csv"));
        fileChooser.setInitialFileName("report_" + System.currentTimeMillis() + ".csv");

        Stage stage = (Stage) exportButton.getScene().getWindow();
        File file = fileChooser.showSaveDialog(stage);

        if (file != null) {
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
                for (int i = 0; i < currentColumnHeaders.size(); i++) {
                    writer.write("\"" + currentColumnHeaders.get(i) + "\"");
                    if (i < currentColumnHeaders.size() - 1) {
                        writer.write(",");
                    }
                }
                writer.newLine();

                for (Object[] row : currentData) {
                    for (int i = 0; i < row.length; i++) {
                        Object value = row[i];
                        String cellValue = value != null ? value.toString() : "";
                        writer.write("\"" + cellValue.replace("\"", "\"\"") + "\"");
                        if (i < row.length - 1) {
                            writer.write(",");
                        }
                    }
                    writer.newLine();
                }

                AlertHelper.showSuccess("Export Successful", "Report exported to: " + file.getAbsolutePath());
            } catch (IOException e) {
                AlertHelper.showError("Export Error", "Failed to export report: " + e.getMessage());
            }
        }
    }
}
