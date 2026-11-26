import java.awt.BorderLayout;
import java.awt.Button;
import java.awt.Desktop;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.Label;
import java.awt.List;
import java.awt.Panel;
import java.awt.TextArea;
import java.awt.TextField;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.TextEvent;
import java.awt.event.TextListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public class APTNotesApp extends Frame {
    private final java.util.List<Report> reports;
    private final List resultsList = new List(20, false);
    private final TextField searchField = new TextField(34);
    private final Label countLabel = new Label();
    private final TextArea detailsArea = new TextArea("Select a report to view its details.", 12, 48, TextArea.SCROLLBARS_VERTICAL_ONLY);
    private final Button openButton = new Button("Open Link");
    private java.util.List<Report> visibleReports = new ArrayList<>();

    private APTNotesApp(java.util.List<Report> reports) {
        super("APT Notes Catalog");
        this.reports = reports;

        setLayout(new BorderLayout(8, 8));
        setSize(1100, 680);

        Panel searchPanel = new Panel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new Label("Search reports:"));
        searchPanel.add(searchField);
        Button clearButton = new Button("Clear");
        searchPanel.add(clearButton);
        searchPanel.add(countLabel);
        add(searchPanel, BorderLayout.NORTH);

        Panel contentPanel = new Panel(new BorderLayout(8, 8));
        detailsArea.setEditable(false);
        contentPanel.add(resultsList, BorderLayout.CENTER);
        contentPanel.add(detailsArea, BorderLayout.EAST);
        add(contentPanel, BorderLayout.CENTER);

        Panel bottomPanel = new Panel(new FlowLayout(FlowLayout.RIGHT));
        openButton.setEnabled(false);
        bottomPanel.add(openButton);
        add(bottomPanel, BorderLayout.SOUTH);

        searchField.addTextListener(new TextListener() {
            @Override
            public void textValueChanged(TextEvent event) {
                refreshResults();
            }
        });
        clearButton.addActionListener(event -> searchField.setText(""));
        resultsList.addItemListener(event -> showSelectedReport());
        openButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                openSelectedReport();
            }
        });
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                dispose();
            }
        });

        refreshResults();
        setLocationRelativeTo(null);
    }

    private void refreshResults() {
        String query = searchField.getText().trim().toLowerCase(Locale.ROOT);
        resultsList.removeAll();
        visibleReports = new ArrayList<>();

        for (Report report : reports) {
            if (query.isEmpty() || report.searchableText().contains(query)) {
                visibleReports.add(report);
                resultsList.add(report.title + "  |  " + report.source + "  |  " + report.year);
            }
        }

        countLabel.setText(visibleReports.size() + " of " + reports.size() + " reports");
        if (visibleReports.isEmpty()) {
            detailsArea.setText("No reports match your search.");
            openButton.setEnabled(false);
        } else {
            resultsList.select(0);
            showSelectedReport();
        }
    }

    private void showSelectedReport() {
        int index = resultsList.getSelectedIndex();
        if (index < 0 || index >= visibleReports.size()) {
            return;
        }

        Report report = visibleReports.get(index);
        detailsArea.setText("Title: " + report.title
                + "\n\nSource: " + report.source
                + "\nDate: " + report.date
                + "\nYear: " + report.year
                + "\n\nFilename: " + report.filename
                + "\nSHA-1: " + report.sha1
                + "\n\nLink: " + report.link);
        openButton.setEnabled(!report.link.isEmpty());
    }

    private void openSelectedReport() {
        int index = resultsList.getSelectedIndex();
        if (index < 0 || index >= visibleReports.size()) {
            return;
        }

        String link = visibleReports.get(index).link;
        try {
            if (!Desktop.isDesktopSupported() || !Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                throw new IOException("Opening links is not supported on this system.");
            }
            Desktop.getDesktop().browse(java.net.URI.create(link));
        } catch (Exception exception) {
            detailsArea.setText("Could not open link: " + exception.getMessage());
        }
    }

    private static java.util.List<Report> loadReports(Path csvPath) throws IOException {
        java.util.List<Report> reports = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(csvPath, StandardCharsets.UTF_8)) {
            java.util.List<String> headers = readCsvRecord(reader);
            if (headers == null || headers.isEmpty()) {
                throw new IOException("The CSV file is empty.");
            }

            Map<String, Integer> columns = new LinkedHashMap<>();
            for (int i = 0; i < headers.size(); i++) {
                String header = headers.get(i).replace("\uFEFF", "").trim().toLowerCase(Locale.ROOT);
                columns.put(header, i);
            }
            String[] requiredHeaders = {"filename", "title", "source", "link", "sha-1", "date", "year"};
            for (String header : requiredHeaders) {
                if (!columns.containsKey(header)) {
                    throw new IOException("Missing required CSV column: " + header);
                }
            }

            java.util.List<String> row;
            while ((row = readCsvRecord(reader)) != null) {
                if (row.size() == 1 && row.get(0).trim().isEmpty()) {
                    continue;
                }
                reports.add(new Report(
                        getColumn(row, columns, "filename"),
                        getColumn(row, columns, "title"),
                        getColumn(row, columns, "source"),
                        getColumn(row, columns, "link"),
                        getColumn(row, columns, "sha-1"),
                        getColumn(row, columns, "date"),
                        getColumn(row, columns, "year")));
            }
        }
        return reports;
    }

    private static String getColumn(java.util.List<String> row, Map<String, Integer> columns, String name) {
        int index = columns.get(name);
        return index < row.size() ? row.get(index).trim() : "";
    }

    private static java.util.List<String> readCsvRecord(BufferedReader reader) throws IOException {
        java.util.List<String> fields = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean inQuotes = false;
        boolean recordStarted = false;
        int value;

        while ((value = reader.read()) != -1) {
            char character = (char) value;
            recordStarted = true;
            if (inQuotes) {
                if (character == '"') {
                    reader.mark(1);
                    int next = reader.read();
                    if (next == '"') {
                        field.append('"');
                    } else {
                        inQuotes = false;
                        if (next != -1) {
                            reader.reset();
                        }
                    }
                } else {
                    field.append(character);
                }
            } else if (character == '"' && field.length() == 0) {
                inQuotes = true;
            } else if (character == ',') {
                fields.add(field.toString());
                field.setLength(0);
            } else if (character == '\n' || character == '\r') {
                if (character == '\r') {
                    reader.mark(1);
                    int next = reader.read();
                    if (next != '\n' && next != -1) {
                        reader.reset();
                    }
                }
                fields.add(field.toString());
                return fields;
            } else {
                field.append(character);
            }
        }

        if (!recordStarted) {
            return null;
        }
        if (inQuotes) {
            throw new IOException("CSV contains an unterminated quoted field.");
        }
        fields.add(field.toString());
        return fields;
    }

    public static void main(String[] args) {
        Path csvPath = args.length > 0 ? Path.of(args[0]) : Path.of("APTnotes.csv");
        try {
            java.util.List<Report> reports = loadReports(csvPath);
            APTNotesApp app = new APTNotesApp(reports);
            app.setVisible(true);
        } catch (IOException exception) {
            System.err.println("Unable to load " + csvPath + ": " + exception.getMessage());
            System.exit(1);
        }
    }

    private static final class Report {
        private final String filename;
        private final String title;
        private final String source;
        private final String link;
        private final String sha1;
        private final String date;
        private final String year;

        private Report(String filename, String title, String source, String link, String sha1, String date, String year) {
            this.filename = filename;
            this.title = title;
            this.source = source;
            this.link = link;
            this.sha1 = sha1;
            this.date = date;
            this.year = year;
        }

        private String searchableText() {
            return (filename + " " + title + " " + source + " " + link + " " + sha1 + " " + date + " " + year)
                    .toLowerCase(Locale.ROOT);
        }
    }
}