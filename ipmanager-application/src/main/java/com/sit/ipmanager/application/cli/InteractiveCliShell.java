package com.sit.ipmanager.application.cli;

import com.sit.ipmanager.core.model.Device;
import com.sit.ipmanager.core.model.DnsQuery;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Runs the interactive command-line interface for the Network IP Monitor
 * and DNS Filtering application.
 *
 * The shell uses a two-column layout. The left side displays live DNS
 * activity, including client IP addresses, device information, requested
 * domains, applications, and whether requests were allowed or blocked.
 * The right side displays available networks, command results, and the
 * interactive command prompt.
 *
 * It regularly refreshes the live DNS feed while allowing users to enter
 * commands without interrupting the display. It also shows connected
 * devices and highlights the device currently selected by the user.
 *
 * This class handles the command-line display and user input. Actual
 * command processing is delegated to the CliCommandProcessor.
 */
public class InteractiveCliShell {

    private static final String GREEN = "\u001B[92m";
    private static final String ORANGE = "\u001B[38;5;208m";
    private static final String DIM = "\u001B[90m";
    private static final String RESET = "\u001B[0m";
    private static final int LEFT_WIDTH = 122;
    private static final int RIGHT_WIDTH = 58;
    private static final int RIGHT_COL_START = LEFT_WIDTH + 4; // after " | "
    private static final int PANE_ROWS = 25;
    private static final DateTimeFormatter TIME_FMT =
            DateTimeFormatter.ofPattern("HH:mm:ss").withZone(ZoneId.systemDefault());

    private final CliCommandProcessor processor;
    private final InputStream in;
    private final PrintStream out;
    private final Object renderLock = new Object();
    private volatile String lastOutput = "Type 'help' for commands or 'devices [1]' to inspect a device.";
    private volatile boolean running = true;
    private volatile int bodyStartRow = 18;
    private volatile int promptRow = 40;

    /**
     * Creates the interactive shell using the supplied command processor,
     * input stream, and output stream.
     *
     * The input stream receives commands entered by the user, while the
     * output stream displays the interface and command results.
     *
     * @param processor command processor responsible for executing user commands
     * @param in input stream used to read commands
     * @param out output stream used to display the interface
     * @throws NullPointerException if any of the supplied arguments is null
     */
    public InteractiveCliShell(CliCommandProcessor processor, InputStream in, PrintStream out) {
        this.processor = Objects.requireNonNull(processor, "processor must not be null");
        this.in = Objects.requireNonNull(in, "in must not be null");
        this.out = Objects.requireNonNull(out, "out must not be null");
    }

    /**
     * Creates the interactive shell using the application's standard
     * input and output streams.
     *
     * @param processor command processor responsible for executing user commands
     */
    public InteractiveCliShell(CliCommandProcessor processor) {
        this(processor, System.in, System.out);
    }

    /**
     * Starts the interactive command-line session.
     *
     * This method creates a background task that refreshes the live DNS
     * activity every two seconds. It then displays the interface and waits
     * for commands entered by the user.
     *
     * Each command is passed to the command processor. Its output is
     * displayed in the right column, and the interface is refreshed after
     * a command is processed. The loop ends when the user exits, the input
     * stream closes, or an input error occurs.
     *
     * The background refresh task is stopped when the session ends.
     */
    public void runLoop() {
        ScheduledExecutorService refresher = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "ndmf-live-feed");
            t.setDaemon(true);
            return t;
        });
        refresher.scheduleAtFixedRate(this::refreshLeftPaneIfIdle, 2, 2, TimeUnit.SECONDS);

        renderScreen();
        BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
        try {
            while (running) {
                String line;
                try {
                    line = reader.readLine();
                } catch (IOException e) {
                    out.println("Input error: " + e.getMessage());
                    break;
                }
                if (line == null) {
                    break;
                }
                CliCommandProcessor.CommandOutcome outcome = processor.execute(line);
                if (outcome.shouldExit()) {
                    running = false;
                    synchronized (renderLock) {
                        out.print("\u001B[" + (bodyStartRow + PANE_ROWS + 1) + ";1H\n" + ORANGE + outcome.output() + RESET + "\n");
                        out.flush();
                    }
                    break;
                }
                if (!outcome.output().isBlank()) {
                    lastOutput = outcome.output();
                }
                renderScreen();
            }
        } finally {
            running = false;
            refresher.shutdownNow();
        }
    }

    /**
     * Refreshes the live DNS activity displayed in the left column.
     *
     * The method first checks whether the shell is still running. If it is,
     * it rebuilds the left column using the latest DNS queries and updates
     * the display without disturbing the cursor position in the right column.
     *
     * Synchronization prevents this background update from interfering
     * with another screen-rendering operation.
     */
    private void refreshLeftPaneIfIdle() {
        if (!running) {
            return;
        }
        synchronized (renderLock) {
            List<String> leftLines = buildLeftColumn();
            out.print("\u001B[s"); // save cursor at right-pane prompt
            for (int i = 0; i < leftLines.size(); i++) {
                out.print("\u001B[" + (bodyStartRow + i) + ";1H");
                out.print(leftLines.get(i));
            }
            out.print("\u001B[u"); // restore cursor to right-pane prompt
            out.flush();
        }
    }

    /**
     * Clears and redraws the complete command-line interface.
     *
     * This method displays the welcome banner and connected-device table,
     * followed by the live DNS feed on the left and the interactive control
     * panel on the right. It also displays the current subnet, active filters,
     * and live-feed position when applicable.
     *
     * The command prompt is placed at a fixed position so that command output
     * does not overwrite it.
     */
    private void renderScreen() {
        synchronized (renderLock) {
            out.print("\u001B[2J\u001B[H");
            printWelcomeBanner();
            int deviceRows = printDevicesBannerTable();
            this.bodyStartRow = 13 + deviceRows;

            List<String> left = buildLeftColumn();
            List<String> right = buildRightColumn();

            String filterTag = processor.getLiveFeedFilter().isBlank() ? "" : " [filter: " + processor.getLiveFeedFilter() + "]";
            String scrollTag = processor.getLiveFeedOffset() > 0 ? " [offset: " + processor.getLiveFeedOffset() + "]" : "";
            out.println(GREEN + padRight("LIVE DNS & APP FEED" + filterTag + scrollTag + " ('up'/'down'/'top')", LEFT_WIDTH)
                    + ORANGE + " | "
                    + GREEN + "INTERACTIVE CONTROL (" + processor.getActiveSubnet().getCidr() + ")" + RESET);
            out.println(DIM + "-".repeat(LEFT_WIDTH) + "-+-" + "-".repeat(RIGHT_WIDTH) + RESET);

            for (int i = 0; i < PANE_ROWS; i++) {
                String l = i < left.size() ? left.get(i) : padRight("", LEFT_WIDTH);
                String r = i < right.size() ? right.get(i) : "";
                out.println(l + ORANGE + " | " + RESET + r);
            }
            out.println(DIM + "-".repeat(LEFT_WIDTH) + "-+-" + "-".repeat(RIGHT_WIDTH) + RESET);

            // Fixed prompt row inside the right column so output never overlaps it
            this.promptRow = bodyStartRow + PANE_ROWS;
            out.print("\u001B[" + promptRow + ";" + RIGHT_COL_START + "H\u001B[K");
            printPrompt();
        }
    }

    /**
     * Displays the devices currently tracked by the application.
     *
     * The table includes each device's number, IP address, MAC address,
     * hostname, and connection status. The currently selected device is
     * highlighted so the user can identify it easily.
     *
     * A maximum of five devices is displayed at a time. If no devices
     * are available, the method displays a message showing the active subnet.
     *
     * @return number of rows used by the device table
     */
    private int printDevicesBannerTable() {
        int fullWidth = LEFT_WIDTH + 3 + RIGHT_WIDTH;
        List<Device> devices = processor.getTrackedDevices();
        Device selected = processor.getSelectedDevice();

        out.println(ORANGE + "CONNECTED DEVICES (use 'devices [1]' to inspect)" + RESET);
        out.println(GREEN + String.format("%-4s | %-15s | %-17s | %-34s | %-10s",
                "#", "IP Address", "MAC Address", "Hostname", "Status") + RESET);
        out.println(DIM + "-".repeat(fullWidth) + RESET);

        int printed = 3;
        if (devices.isEmpty()) {
            out.println("  (no tracked devices in " + processor.getActiveSubnet().getCidr() + ")");
            printed++;
        } else {
            int maxShow = Math.min(devices.size(), 5);
            for (int i = 0; i < maxShow; i++) {
                Device d = devices.get(i);
                boolean isSel = selected != null && selected.getMacAddress().equals(d.getMacAddress());
                String idx = (isSel ? "*" : " ") + "[" + (i + 1) + "]";
                String host = d.getHostname().isBlank() ? "-" : padOrFit(d.getHostname(), 34);
                String color = isSel ? GREEN : RESET;
                out.println(color + String.format("%-4s | %-15s | %-17s | %-34s | %-10s",
                        idx, d.getIpAddress(), d.getMacAddress(), host, d.getStatus()) + RESET);
                printed++;
            }
        }
        out.println(DIM + "-".repeat(fullWidth) + RESET);
        return printed + 1;
    }

    /**
     * Builds the content displayed in the left column of the interface.
     *
     * The column contains the latest DNS queries, including their timestamps,
     * client IP addresses, device names, MAC addresses, requested domains,
     * recognized applications, and filtering results.
     *
     * Blocked and allowed requests are displayed using different colors.
     * Long domain names are divided into smaller lines to fit the available
     * column width. If there are no queries, the method displays the current
     * capture status and basic instructions for testing the application.
     *
     * @return list of formatted lines for the live DNS activity panel
     */
    private List<String> buildLeftColumn() {
        List<String> lines = new ArrayList<>();
        String header = String.format("%-8s | %-15s | %-16s | %-17s | %-28s | %-11s | %-7s",
                "Time", "IP", "Device", "MAC", "Content", "App", "Status");
        lines.add(ORANGE + padRight(header, LEFT_WIDTH) + RESET);
        lines.add(DIM + padRight("-".repeat(8) + "-+-" + "-".repeat(15) + "-+-" + "-".repeat(16)
                + "-+-" + "-".repeat(17) + "-+-" + "-".repeat(28) + "-+-" + "-".repeat(11)
                + "-+-" + "-".repeat(7), LEFT_WIDTH) + RESET);

        List<DnsQuery> queries = processor.getLiveQueries(PANE_ROWS);
        if (queries.isEmpty()) {
            lines.add(padRight("(no live DNS queries yet)", LEFT_WIDTH));
            lines.add(DIM + padRight(processor.getCaptureStatus(), LEFT_WIDTH) + RESET);
            lines.add(DIM + padRight("Install Npcap (npcap.com) for automatic port 53,", LEFT_WIDTH) + RESET);
            lines.add(DIM + padRight("or use 'log-add <ip> <domain>' to test live.", LEFT_WIDTH) + RESET);
        } else {
            for (DnsQuery q : queries) {
                if (lines.size() >= PANE_ROWS) {
                    break;
                }
                String time = TIME_FMT.format(q.getTimestamp());
                String ip = q.getClientIp().toString();
                String dev = padOrFit(processor.resolveDeviceNameForIp(q.getClientIp()), 16);
                String mac = processor.resolveMacForIp(q.getClientIp());
                String app = processor.resolveAppName(q.getDomain());
                String appCol = app.equalsIgnoreCase(q.getDomain()) ? "-" : app;
                String tag = q.isBlocked() ? "BLOCKED" : "ALLOWED";
                String color = q.isBlocked() ? ORANGE : GREEN;

                List<String> contentChunks = wrapText(q.getDomain(), 28);
                for (int c = 0; c < contentChunks.size(); c++) {
                    if (lines.size() >= PANE_ROWS) {
                        break;
                    }
                    String row = c == 0
                            ? String.format("%-8s | %-15s | %-16s | %-17s | %-28s | %-11s | %-7s",
                                    time, ip, dev, mac, contentChunks.get(c), padOrFit(appCol, 11), tag)
                            : String.format("%-8s | %-15s | %-16s | %-17s | %-28s | %-11s | %-7s",
                                    "", "", "", "", contentChunks.get(c), "", "");
                    lines.add(color + padRight(row, LEFT_WIDTH) + RESET);
                }
            }
        }
        while (lines.size() < PANE_ROWS) {
            lines.add(padRight("", LEFT_WIDTH));
        }
        return lines;
    }

    /**
     * Limits a string to the specified maximum length.
     *
     * If the text is longer than the allowed length, the extra characters
     * are removed. A null value is treated as an empty string.
     *
     * @param text text that needs to fit within the available space
     * @param max maximum number of characters to keep
     * @return shortened text, or an empty string if the input is null
     */
    private static String padOrFit(String text, int max) {
        if (text == null) {
            return "";
        }
        return text.length() <= max ? text : text.substring(0, max);
    }

    /**
     * Builds the content displayed in the right column of the interface.
     *
     * It first lists the available network interfaces and identifies the
     * currently active subnet. It then displays the most recent command
     * output, wrapping long lines so they fit within the right column.
     *
     * The remaining space is filled with empty lines to maintain the
     * fixed height of the interface.
     *
     * @return list of formatted lines for the network and command-output panel
     */
    private List<String> buildRightColumn() {
        List<String> lines = new ArrayList<>();
        var interfaces = processor.getAvailableInterfaces();
        String activeCidr = processor.getActiveSubnet().getCidr();
        lines.add(ORANGE + "Networks (use 'subnet [1]' to switch):" + RESET);
        if (interfaces.isEmpty()) {
            lines.add("  (no active interfaces)");
        } else {
            for (int i = 0; i < Math.min(interfaces.size(), 4); i++) {
                var info = interfaces.get(i);
                boolean isActive = activeCidr.equals(info.subnet().getCidr());
                String prefix = isActive ? GREEN + "*[" + (i + 1) + "] " : " [" + (i + 1) + "] ";
                lines.add(prefix + info.subnet().getCidr() + " (" + info.localIp() + ")" + RESET);
            }
        }
        lines.add("");
        lines.add(ORANGE + "Command Output:" + RESET);
        for (String outLine : lastOutput.split("\\R")) {
            for (String wrapped : wrapText(outLine, RIGHT_WIDTH)) {
                if (lines.size() >= PANE_ROWS - 1) {
                    break;
                }
                lines.add(wrapped);
            }
        }
        while (lines.size() < PANE_ROWS - 1) {
            lines.add("");
        }
        return lines;
    }

    /**
     * Displays the command prompt for the current user.
     *
     * Signed-in users see their username beside the application prompt.
     * Users who have not signed in see the standard guest prompt.
     */
    private void printPrompt() {
        String user = processor.getAuthenticatedUser();
        out.print(user != null
                ? GREEN + "ndmf" + ORANGE + " (" + user + ")> " + RESET
                : GREEN + "ndmf" + ORANGE + "> " + RESET);
        out.flush();
    }

    /**
     * Adjusts a string so that it occupies exactly the requested width.
     *
     * Text that is too long is shortened. Shorter text is padded with
     * spaces on the right. Null input is treated as an empty string.
     *
     * @param text text to adjust
     * @param width required output width
     * @return string adjusted to the requested width
     */
    private static String padRight(String text, int width) {
        String clean = text == null ? "" : text;
        if (clean.length() >= width) {
            return clean.substring(0, width);
        }
        return clean + " ".repeat(width - clean.length());
    }

    /**
     * Splits long text into smaller pieces that fit within a given width.
     *
     * The method divides the text into consecutive sections without
     * changing the original character order. Empty or null text produces
     * a list containing one empty string.
     *
     * @param text text to divide into smaller sections
     * @param width maximum number of characters in each section
     * @return list of text sections, each no longer than the specified width
     */
    private static List<String> wrapText(String text, int width) {
        if (text == null || text.isEmpty()) {
            return List.of("");
        }
        List<String> out = new ArrayList<>();
        int idx = 0;
        while (idx < text.length()) {
            int end = Math.min(idx + width, text.length());
            out.add(text.substring(idx, end));
            idx = end;
        }
        return out;
    }

    /**
     * Displays the welcome banner when the command-line interface starts.
     *
     * The banner contains the application's ASCII logo, application name,
     * version number, and a short guide showing useful starting commands.
     */
    private void printWelcomeBanner() {
        out.println();
        out.println(GREEN + "   _   _ " + ORANGE + "\\  " + GREEN + " ____  " + ORANGE + "\\  " + GREEN + " __  __ " + ORANGE + "\\  " + GREEN + " _____ " + ORANGE + "\\" + RESET);
        out.println(GREEN + "  | \\ | |" + ORANGE + " \\ " + GREEN + "|  _ \\ " + ORANGE + " \\ " + GREEN + "|  \\/  |" + ORANGE + " \\ " + GREEN + "|  ___|" + ORANGE + " \\" + RESET);
        out.println(GREEN + "  |  \\| |" + ORANGE + "  |" + GREEN + "| | | |" + ORANGE + "  |" + GREEN + "| |\\/| |" + ORANGE + "  |" + GREEN + "| |_   " + ORANGE + "  |" + RESET);
        out.println(GREEN + "  | |\\  |" + ORANGE + "  |" + GREEN + "| |_| |" + ORANGE + "  |" + GREEN + "| |  | |" + ORANGE + "  |" + GREEN + "|  _|  " + ORANGE + "  |" + RESET);
        out.println(GREEN + "  |_| \\_|" + ORANGE + " / " + GREEN + "|____/ " + ORANGE + " / " + GREEN + "|_|  |_|" + ORANGE + " / " + GREEN + "|_|    " + ORANGE + " /" + RESET);
        out.println(ORANGE + "   \\___\\_/   \\____/    \\___\\_/   \\__|/" + RESET);
        out.println(ORANGE + "  ==================================================" + RESET);
        out.println(GREEN + "   Network IP Monitor & DNS Filtering CLI" + DIM + " (v0.1.0)" + RESET);
        out.println(DIM + "   Type " + ORANGE + "'help'" + DIM + " for commands, " + GREEN + "'login <user> <pass>'" + DIM + " to sign in, " + ORANGE + "'exit'" + DIM + " to quit." + RESET);
        out.println();
    }
}
