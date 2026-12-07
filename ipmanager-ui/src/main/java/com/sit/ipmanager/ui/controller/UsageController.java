package com.sit.ipmanager.ui.controller;

import com.sit.ipmanager.application.usage.AppResolver;
import com.sit.ipmanager.application.usage.SiteNameResolver;
import com.sit.ipmanager.application.usage.UsageLogService;
import com.sit.ipmanager.application.usage.UsageSummary;
import com.sit.ipmanager.core.model.AppCatalogEntry;
import com.sit.ipmanager.ui.viewmodel.WebsiteUsageRow;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import java.util.List;

/** Controller for website and application usage analytics. */
public class UsageController {

    private final UsageLogService usageLogService;
    private final AppResolver appResolver;
    private final SiteNameResolver siteNameResolver;

    @FXML private Label summaryLabel;
    @FXML private TableView<WebsiteUsageRow> usageTable;

    public UsageController(
            UsageLogService usageLogService,
            AppResolver appResolver,
            SiteNameResolver siteNameResolver) {
        this.usageLogService = usageLogService;
        this.appResolver = appResolver;
        this.siteNameResolver = siteNameResolver;
    }

    @FXML
    public void initialize() {
        refresh();
    }

    @FXML
    public void refresh() {
        UsageSummary summary = usageLogService.summarizeRecent(500, 25);
        summaryLabel.setText(String.format("Total: %d | Blocked: %d (%.1f%%)",
                summary.totalQueries(), summary.blockedQueries(), summary.blockedPercentage()));
        List<WebsiteUsageRow> rows = summary.topDomains().entrySet().stream()
                .map(e -> {
                    String domain = e.getKey();
                    String site = siteNameResolver.resolveDisplayName(domain);
                    String category = appResolver.resolve(domain)
                            .map(AppCatalogEntry::category)
                            .map(Enum::name)
                            .orElse("OTHER");
                    return new WebsiteUsageRow(site, domain, category, e.getValue());
                })
                .toList();
        usageTable.setItems(FXCollections.observableArrayList(rows));
    }
}
