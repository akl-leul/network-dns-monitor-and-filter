package com.sit.ipmanager.ui.controller;

import com.sit.ipmanager.application.filtering.RuleService;
import com.sit.ipmanager.core.model.BlockMode;
import com.sit.ipmanager.core.model.BlockRule;
import com.sit.ipmanager.core.port.BlockRuleRepository;
import com.sit.ipmanager.ui.viewmodel.RuleRow;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

/** Controller for managing DNS domain block and allow rules. */
public class RulesController {

    private final RuleService ruleService;
    private final BlockRuleRepository blockRuleRepository;

    @FXML private TextField domainField;
    @FXML private ComboBox<BlockMode> modeCombo;
    @FXML private TextField commentField;
    @FXML private TableView<RuleRow> rulesTable;

    public RulesController(RuleService ruleService, BlockRuleRepository blockRuleRepository) {
        this.ruleService = ruleService;
        this.blockRuleRepository = blockRuleRepository;
    }

    @FXML
    public void initialize() {
        modeCombo.setItems(FXCollections.observableArrayList(BlockMode.values()));
        modeCombo.getSelectionModel().select(BlockMode.BLOCK);
        refresh();
    }

    @FXML
    public void addRule() {
        String domain = domainField.getText();
        if (domain == null || domain.isBlank()) {
            return;
        }
        BlockRule rule = ruleService.addRule(domain, modeCombo.getValue(), commentField.getText());
        blockRuleRepository.save(rule);
        domainField.clear();
        commentField.clear();
        refresh();
    }

    @FXML
    public void refresh() {
        rulesTable.setItems(FXCollections.observableArrayList(
                ruleService.getAllRules().stream().map(RuleRow::from).toList()));
    }
}
