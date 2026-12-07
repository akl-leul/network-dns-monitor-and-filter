package com.sit.ipmanager.ui;

import com.sit.ipmanager.application.filtering.FilterEngine;
import com.sit.ipmanager.application.filtering.QueryLogService;
import com.sit.ipmanager.application.filtering.RuleService;
import com.sit.ipmanager.application.inventory.InventoryService;
import com.sit.ipmanager.application.pool.IpPoolService;
import com.sit.ipmanager.application.report.ReportService;
import com.sit.ipmanager.application.security.AdminAuthService;
import com.sit.ipmanager.application.security.AuditService;
import com.sit.ipmanager.application.security.ConsentService;
import com.sit.ipmanager.application.security.PasswordHasher;
import com.sit.ipmanager.application.usage.AppResolver;
import com.sit.ipmanager.application.usage.CategoryClassifier;
import com.sit.ipmanager.application.usage.SiteNameResolver;
import com.sit.ipmanager.application.usage.UsageLogService;
import com.sit.ipmanager.core.model.Subnet;
import com.sit.ipmanager.core.port.*;
import com.sit.ipmanager.infrastructure.persistence.*;
import com.sit.ipmanager.ui.controller.*;
import com.sit.ipmanager.ui.navigation.Navigator;
import java.lang.reflect.Constructor;

/** Composition root wiring SQLite persistence, application services, and JavaFX controllers. */
public class AppBootstrap {

    private final DeviceRepository deviceRepository;
    private final InventoryRepository inventoryRepository;
    private final AlertRepository alertRepository;
    private final BlockRuleRepository blockRuleRepository;
    private final ScanRepository scanRepository;
    private final SettingsRepository settingsRepository;
    private final InventoryService inventoryService;
    private final IpPoolService ipPoolService;
    private final FilterEngine filterEngine;
    private final RuleService ruleService;
    private final QueryLogService queryLogService;
    private final UsageLogService usageLogService;
    private final ReportService reportService;
    private final AuditService auditService;
    private final AdminAuthService adminAuthService;
    private final ConsentService consentService;

    public AppBootstrap(String jdbcUrl) {
        new MigrationRunner(jdbcUrl).migrate();
        this.deviceRepository = new JdbcDeviceRepository(jdbcUrl);
        this.inventoryRepository = new JdbcInventoryRepository(jdbcUrl);
        this.alertRepository = new JdbcAlertRepository(jdbcUrl);
        this.blockRuleRepository = new JdbcBlockRuleRepository(jdbcUrl);
        this.scanRepository = new JdbcScanRepository(jdbcUrl);
        this.settingsRepository = new JdbcSettingsRepository(jdbcUrl);

        this.inventoryService = new InventoryService(deviceRepository);
        this.ipPoolService = new IpPoolService(new Subnet("Lab Subnet", "192.168.1.0/24"));
        this.filterEngine = new FilterEngine();
        this.ruleService = new RuleService(filterEngine);
        this.queryLogService = new QueryLogService(5000);
        CategoryClassifier classifier = new CategoryClassifier();
        this.usageLogService = new UsageLogService(queryLogService, classifier);
        this.reportService = new ReportService(inventoryService, queryLogService, classifier);
        this.auditService = new AuditService();
        this.adminAuthService = new AdminAuthService(new JdbcAdminUserRepository(jdbcUrl), new PasswordHasher());
        this.consentService = new ConsentService(new JdbcConsentRepository(jdbcUrl));

        // Seed persisted rules into filter engine
        blockRuleRepository.findEnabled()
                .forEach(r -> ruleService.addRule(r.getDomainPattern(), r.getMode(), r.getComment()));
    }

    public Object createController(Class<?> type, Navigator navigator) {
        if (type == LoginController.class) return new LoginController(adminAuthService, navigator);
        if (type == MainLayoutController.class) return new MainLayoutController(navigator);
        if (type == DashboardController.class) return new DashboardController(inventoryService, alertRepository, queryLogService);
        if (type == DevicesController.class) return new DevicesController(inventoryService);
        if (type == InventoryController.class) return new InventoryController(inventoryRepository);
        if (type == IpPoolController.class) return new IpPoolController(ipPoolService);
        if (type == RulesController.class) return new RulesController(ruleService, blockRuleRepository);
        if (type == LiveFilterController.class) return new LiveFilterController(queryLogService);
        if (type == AlertsController.class) return new AlertsController(alertRepository);
        if (type == UsageController.class) return new UsageController(usageLogService, new AppResolver(), new SiteNameResolver());
        if (type == HistoryController.class) return new HistoryController(scanRepository, queryLogService);
        if (type == ReportsController.class) return new ReportsController(reportService, ipPoolService.getSubnet());
        if (type == SettingsController.class) return new SettingsController(settingsRepository, auditService);
        if (type == AuthorizationDialogController.class) return new AuthorizationDialogController(consentService);
        try {
            Constructor<?> ctor = type.getDeclaredConstructor();
            return ctor.newInstance();
        } catch (Exception ex) {
            throw new IllegalStateException("Cannot instantiate controller: " + type.getName(), ex);
        }
    }
}
