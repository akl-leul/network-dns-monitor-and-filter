
package com.sit.ipmanager.core.model;

/**
 * Defines the file formats available when exporting reports from the IP and
 * DNS monitoring system.
 *
 * <p>Reporting services and user interface export features use this enum
 * to determine how report data should be prepared and saved.
 *
 * <p>The available formats support different purposes. CSV files are useful
 * for working with data in spreadsheets or scripts, while PDF files are
 * suitable for sharing and printing reports.
 */
public enum ReportFormat {

    /**
     * Represents the Comma-Separated Values (CSV) file format.
     *
     * <p>CSV files store data as rows and columns, making them useful for
     * opening reports in spreadsheet applications or processing them
     * with scripts and other programs.
     */
    CSV,

    /**
     * Represents the Portable Document Format (PDF).
     *
     * <p>PDF files preserve a consistent document layout and are useful
     * when reports need to be shared, viewed, or printed.
     */
    PDF
}
