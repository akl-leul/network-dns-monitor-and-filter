package com.sit.ipmanager.ui.controller;

import com.sit.ipmanager.application.filtering.QueryLogService;
import com.sit.ipmanager.ui.viewmodel.QueryFeedRow;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableView;

/** Controller for the live DNS query feed screen. */
public class LiveFilterController {

    private final QueryLogService queryLogService;

    @FXML private TableView<QueryFeedRow> queryTable;

    public LiveFilterController(QueryLogService queryLogService) {
        this.queryLogService = queryLogService;
    }

    @FXML
    public void initialize() {
        refresh();
    }

    @FXML
    public void refresh() {
        queryTable.setItems(FXCollections.observableArrayList(
                queryLogService.getRecentQueries(200).stream().map(QueryFeedRow::from).toList()));
    }
}
