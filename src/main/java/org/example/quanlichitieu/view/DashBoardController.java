package org.example.quanlichitieu.view;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import org.example.quanlichitieu.viewmodel.DashBoardViewModel;
import java.net.URL;
import java.util.ResourceBundle;

public class DashBoardController implements Initializable {
    @FXML
    private LineChart<String, Number> lineChart;
    @FXML
    private Label lblTotal1;
    @FXML
    private Label lblTotal2;
    @FXML
    private Label lblTotal3;
    @FXML
    private Label lblTotal4;
    @FXML
    private Label lblPercent1;
    @FXML
    private Label lblPercent2;
    @FXML
    private Label lblPercent3;
    @FXML
    private Label lblPercent4;
    @FXML
    private CategoryAxis axisX;
    @FXML
    private NumberAxis axisY;
    @FXML
    private HBox warningBox;
    @FXML
    private Label lblWarningMessage;
    @FXML
    private Button btnWeekly;
    @FXML
    private Button btnMonthly;
    @FXML
    private Button btnYearly;

    private DashBoardViewModel dashBoardViewModel;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        dashBoardViewModel = DashBoardViewModel.getInstance();
        setUpBindings();
        // Set initial state
        btnMonthly.setStyle("-fx-background-color: #29C36A;");
        btnWeekly.setStyle("-fx-background-color: #1D8BF1; -fx-opacity: 0.7;");
        btnYearly.setStyle("-fx-background-color: #2E623D; -fx-opacity: 0.7;");
    }

    private void setUpBindings(){
        lblTotal1.textProperty().bindBidirectional(dashBoardViewModel.totalAmountProperty());
        lblTotal2.textProperty().bindBidirectional(dashBoardViewModel.totalIncomeProperty());
        lblTotal3.textProperty().bindBidirectional(dashBoardViewModel.totalExpenseProperty());
        lblTotal4.textProperty().bindBidirectional(dashBoardViewModel.totalSaveProperty());
        lineChart.setData(dashBoardViewModel.getListChart());
        
        // Bind warning box visibility to negative balance property
        warningBox.visibleProperty().bind(dashBoardViewModel.negativeBalanceWarningProperty());
        lblWarningMessage.textProperty().bind(dashBoardViewModel.negativeBalanceWarningMessageProperty());
    }

    @FXML
    private void handleWeeklyChart() {
        updateChartPeriod("week");
        btnWeekly.setStyle("-fx-background-color: #1D8BF1;");
        btnMonthly.setStyle("-fx-background-color: #29C36A; -fx-opacity: 0.7;");
        btnYearly.setStyle("-fx-background-color: #2E623D; -fx-opacity: 0.7;");
        lineChart.setTitle("BIỂU ĐỒ TỔNG TIỀN TRONG 6 TUẦN GẦN NHẤT");
        axisX.setLabel("TUẦN");
    }

    @FXML
    private void handleMonthlyChart() {
        updateChartPeriod("month");
        btnWeekly.setStyle("-fx-background-color: #1D8BF1; -fx-opacity: 0.7;");
        btnMonthly.setStyle("-fx-background-color: #29C36A;");
        btnYearly.setStyle("-fx-background-color: #2E623D; -fx-opacity: 0.7;");
        lineChart.setTitle("BIỂU ĐỒ TỔNG TIỀN TRONG 6 THÁNG GẦN NHẤT");
        axisX.setLabel("THÁNG");
    }

    @FXML
    private void handleYearlyChart() {
        updateChartPeriod("year");
        btnWeekly.setStyle("-fx-background-color: #1D8BF1; -fx-opacity: 0.7;");
        btnMonthly.setStyle("-fx-background-color: #29C36A; -fx-opacity: 0.7;");
        btnYearly.setStyle("-fx-background-color: #2E623D;");
        lineChart.setTitle("BIỂU ĐỒ TỔNG TIỀN TRONG 6 NĂM GẦN NHẤT");
        axisX.setLabel("NĂM");
    }

    private void updateChartPeriod(String period) {
        lineChart.getData().clear();
        lineChart.setData(dashBoardViewModel.getListChartByPeriod(period));
    }
}
