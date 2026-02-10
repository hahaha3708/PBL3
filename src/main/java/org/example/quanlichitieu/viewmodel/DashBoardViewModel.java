package org.example.quanlichitieu.viewmodel;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.chart.XYChart;
import lombok.Getter;
import org.example.quanlichitieu.model.service.Service;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Map;

public class DashBoardViewModel {
    private static DashBoardViewModel instance = null;

    private final StringProperty totalAmount = new SimpleStringProperty("");
    private final StringProperty totalIncome = new SimpleStringProperty("");
    private final StringProperty totalExpense = new SimpleStringProperty("");
    private final StringProperty totalSave = new SimpleStringProperty("");
    private final StringProperty percent1 = new SimpleStringProperty("");
    private final StringProperty percent2 = new SimpleStringProperty("");
    private final StringProperty percent3 = new SimpleStringProperty("");
    private final StringProperty percent4 = new SimpleStringProperty("");
    private final BooleanProperty negativeBalanceWarning = new SimpleBooleanProperty(false);
    private final StringProperty negativeBalanceWarningMessage = new SimpleStringProperty("Vui lòng kiểm tra lại các khoản chi tiêu!");

    @Getter
    private ObservableList<XYChart.Series<String, Number>> listChart = FXCollections.observableArrayList();

    private final Service service;
    private static final String CURRENCY_FORMAT = "#,### VNĐ";

    private DashBoardViewModel() {
        this.service = new Service();
        this.loadDataToPanel();
        this.loadDataToChart();
    }

    public static synchronized DashBoardViewModel getInstance() {
        if (instance == null) {
            instance = new DashBoardViewModel();
        }
        return instance;
    }

    public void refreshData() {
        loadDataToPanel();
        loadDataToChart();
    }

    private void loadDataToPanel() {
        Map<String, Double> data = service.getDataToPanel();
        double calculatedTotalAmount = data.get("totalAmount");
        double calculatedTotalIncome = data.get("totalIncome");
        double calculatedTotalExpense = Math.abs(data.get("totalExpense"));
        double calculatedTotalSave = data.get("totalSave");

        if (calculatedTotalAmount < 0) {
            negativeBalanceWarning.set(true);
            negativeBalanceWarningMessage.set("Vui lòng kiểm tra lại các khoản chi tiêu!");
        } else {
            negativeBalanceWarning.set(false);
        }

        totalAmount.set(formatString(calculatedTotalAmount));
        totalIncome.set(formatString(calculatedTotalIncome));
        totalExpense.set(formatString(calculatedTotalExpense));
        totalSave.set(formatString(calculatedTotalSave));

        double totalAll = calculatedTotalAmount + calculatedTotalSave;
        percent1.set(calculatePercent(calculatedTotalAmount, totalAll));
        percent2.set(calculatePercent(calculatedTotalIncome, totalAll));
        percent3.set(calculatePercent(calculatedTotalExpense, totalAll));
        percent4.set(calculatePercent(calculatedTotalSave, totalAll));
    }

    private void loadDataToChart() {
        listChart = service.getDataToChart();
    }

    private String calculatePercent(double value, double total) {
        if (total == 0) return "0%";
        double percent = (value / total) * 100;
        return String.format("%.1f%%", percent);
    }

    private String formatString(double value) {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols();
        symbols.setGroupingSeparator('.');
        DecimalFormat df = new DecimalFormat(CURRENCY_FORMAT, symbols);
        return df.format(value);
    }

    public StringProperty totalAmountProperty() {
        return totalAmount;
    }

    public StringProperty totalIncomeProperty() {
        return totalIncome;
    }

    public StringProperty totalExpenseProperty() {
        return totalExpense;
    }

    public StringProperty totalSaveProperty() {
        return totalSave;
    }

    public StringProperty percent1Property() {
        return percent1;
    }

    public StringProperty percent2Property() {
        return percent2;
    }

    public StringProperty percent3Property() {
        return percent3;
    }

    public StringProperty percent4Property() {
        return percent4;
    }

    public BooleanProperty negativeBalanceWarningProperty() {
        return negativeBalanceWarning;
    }

    public StringProperty negativeBalanceWarningMessageProperty() {
        return negativeBalanceWarningMessage;
    }

    public ObservableList<XYChart.Series<String, Number>> getListChart() {
        return listChart;
    }

    public ObservableList<XYChart.Series<String, Number>> getListChartByPeriod(String period) {
        return service.getDataToChartByPeriod(period);
    }
}
