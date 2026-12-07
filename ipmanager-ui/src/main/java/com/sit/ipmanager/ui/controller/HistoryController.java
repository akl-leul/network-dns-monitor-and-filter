package com.sit.ipmanager.ui.controller;

import com.sit.ipmanager.application.filtering.QueryLogService;
import com.sit.ipmanager.core.port.ScanRepository;
import com.sit.ipmanager.ui.viewmodel.QueryFeedRow;
import com.sit.ipmanager.ui.viewmodel.ScanRow;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableView;

/** Controller for historical subnet scans and DNS query records. */
public class HistoryController {

    private final ScanRepository scanRepository;
    private final QueryLogService queryLogService;

    @FXML private TableView<ScanRow> scansTable;
    @FXML private TableView<QueryFeedRow> queriesTable;

    public HistoryController(ScanRepository scanRepository, QueryLogService queryLogService) {
        this.scanRepository = scanRepository;
        this.queryLogService = queryLogService;
    }

    @FXML
    public void initialize() {
        refresh();
    }

    @FXML
    public void refresh() {
        scansTable.setItems(FXCollections.observableArrayList(
                scanRepository.findRecent(50).stream().map(ScanRow::from).toList()));
        queriesTable.setItems(FXCollections.observableArrayList(
                queryLogService.getRecentQueries(100).stream().map(QueryFeedRow::from).toList()));
    }
}
