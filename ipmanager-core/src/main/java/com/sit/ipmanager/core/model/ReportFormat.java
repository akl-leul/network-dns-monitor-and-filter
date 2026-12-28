package com.sit.ipmanager.core.model;

/**
 * Lists the file formats that can be used when exporting reports from the IP
 * and DNS monitoring system.
 *
 * <p>Reporting services and export features in the user interface check this
 * enum to decide how to format and save report data.
 *
 * <p>Each format serves a different need: CSV works best when you want to
 * inspect or process raw data in spreadsheets and scripts, while PDF is ideal
 * for sharing, viewing, and printing cleanly formatted reports.
 */
public enum ReportFormat {

    /**
     * Comma-Separated Values (CSV) format.
     *
     * <p>CSV files store report data in plain rows and columns, making them
     * easy to open in spreadsheet tools or process automatically with scripts
     * and other programs.
     */
    CSV,

    /**
     * Portable Document Format (PDF).
     *
     * <p>PDF files keep their layout and appearance consistent across devices,
     * making them a good choice when reports need to be shared, viewed, or
     * printed.
     */
    PDF
}
