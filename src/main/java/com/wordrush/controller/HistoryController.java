package com.wordrush.controller;

import com.wordrush.model.MatchHistory;
import com.wordrush.util.MatchHistoryDAO;
import com.wordrush.util.SceneManager;
import com.wordrush.util.SessionManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.*;
import javafx.scene.control.*;

import java.net.URL;
import java.sql.SQLException;
import java.util.List;
import java.util.ResourceBundle;

public class HistoryController implements Initializable {

    @FXML private Label                        titleLabel;

    // TableView columns
    @FXML private TableView<MatchHistory>       historyTable;
    @FXML private TableColumn<MatchHistory, Number>  colWpm;
    @FXML private TableColumn<MatchHistory, Number>  colScore;
    @FXML private TableColumn<MatchHistory, Number>  colAccuracy;
    @FXML private TableColumn<MatchHistory, String>  colDifficulty;
    @FXML private TableColumn<MatchHistory, Number>  colDestroyed;
    @FXML private TableColumn<MatchHistory, Number>  colMissed;
    @FXML private TableColumn<MatchHistory, String>  colDate;

    // WPM Line Chart
    @FXML private LineChart<String, Number>    wpmChart;
    @FXML private CategoryAxis                  xAxis;
    @FXML private NumberAxis                    yAxis;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        titleLabel.setText(SessionManager.getCurrentPlayer().getUsername() + "'s Performance History");

        // Wire up table columns to model properties
        colWpm.setCellValueFactory(c -> c.getValue().wpmProperty());
        colScore.setCellValueFactory(c -> c.getValue().scoreProperty());
        colAccuracy.setCellValueFactory(c -> c.getValue().accuracyProperty());
        colDifficulty.setCellValueFactory(c -> c.getValue().difficultyProperty());
        colDestroyed.setCellValueFactory(c -> c.getValue().wordsDestroyedProperty());
        colMissed.setCellValueFactory(c -> c.getValue().wordsMissedProperty());
        colDate.setCellValueFactory(c -> c.getValue().playedAtProperty());

        loadData();
    }

    private void loadData() {
        try {
            List<MatchHistory> matches = MatchHistoryDAO.getHistoryForPlayer(
                SessionManager.getCurrentPlayer().getId()
            );

            // Populate table (already sorted newest-first from the query)
            ObservableList<MatchHistory> tableData = FXCollections.observableArrayList(matches);
            historyTable.setItems(tableData);

            // Build WPM line chart (oldest-first for a time-series that reads left to right)
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName("WPM over time");

            // Reverse to get chronological order for chart
            for (int i = matches.size() - 1; i >= 0; i--) {
                MatchHistory m = matches.get(i);
                series.getData().add(new XYChart.Data<>(m.getPlayedAt(), m.getWpm()));
            }

            wpmChart.getData().clear();
            wpmChart.getData().add(series);

            if (matches.isEmpty()) {
                historyTable.setPlaceholder(new Label("No games played yet. Go play!"));
            }

        } catch (SQLException e) {
            historyTable.setPlaceholder(new Label("Error loading history: " + e.getMessage()));
        }
    }

    @FXML
    private void handleBack() {
        SceneManager.switchTo(SceneManager.LOBBY_SCREEN);
    }
}
