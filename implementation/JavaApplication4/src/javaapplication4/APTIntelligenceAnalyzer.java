/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package javaapplication4;

/**
 *
 * @author HP
 */
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;

public class APTIntelligenceAnalyzer {

    // Record structure representing a CTI report entry from APTnotes.csv
    public static class CTIReport {
        String filename;
        String title;
        String source;
        String link;
        String sha1;
        String date;
        String year;

        public CTIReport(String filename, String title, String source, String link, String sha1, String date, String year) {
            this.filename = filename;
            this.title = title;
            this.source = source;
            this.link = link;
            this.sha1 = sha1;
            this.date = date;
            this.year = year;
        }

        @Override
        public String toString() {
            return String.format("[%s] Year: %s | Source: %s\n  Title: %s\n  File: %s\n  SHA1: %s\n",
                    date, year, source, title, filename, sha1);
        }
    }

    private List<CTIReport> reports;

    public APTIntelligenceAnalyzer() {
        reports = new ArrayList<>();
    }

    // Load and parse the dataset with provenance tracking
    public void loadDataset(String csvFilePath) {
        int loadedCount = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(csvFilePath))) {
            String line;
            boolean isHeader = true;
            while ((line = br.readLine()) != null) {
                if (isHeader) {
                    isHeader = false; // Skip CSV header row
                    continue;
                }
                String[] fields = parseCSVLine(line);
                if (fields.length >= 7) {
                    reports.add(new CTIReport(fields[0], fields[1], fields[2], fields[3], fields[4], fields[5], fields[6]));
                    loadedCount++;
                }
            }
            System.out.println("[+] Successfully loaded " + loadedCount + " campaign reports from " + csvFilePath + ".\n");
        } catch (IOException e) {
            System.err.println("[-] Error reading dataset file: " + e.getMessage());
        }
    }

    // Handles comma-separated values with quoted fields
    private String[] parseCSVLine(String line) {
        List<String> tokens = new ArrayList<>();
        boolean inQuotes = false;
        StringBuilder sb = new StringBuilder();
        
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                inQuotes = !inQuotes;
            } else if (c == ',' && !inQuotes) {
                tokens.add(sb.toString().trim());
                sb.setLength(0);
            } else {
                sb.append(c);
            }
        }
        tokens.add(sb.toString().trim());
        return tokens.toArray(new String[0]);
    }

    // Baseline 1: Filter/Query by Intelligence Source (Source Reliability Rule)
    public void analyzeBySource() {
        Map<String, Integer> sourceCounts = new HashMap<>();
        for (CTIReport r : reports) {
            sourceCounts.put(r.source, sourceCounts.getOrDefault(r.source, 0) + 1);
        }

        System.out.println("=== CTI Source Distribution (Top Reporting Organizations) ===");
        sourceCounts.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(10)
                .forEach(entry -> System.out.printf(" - %s: %d reports\n", entry.getKey(), entry.getValue()));
        System.out.println();
    }

    // Baseline 2: Temporal Distribution Analysis (RQ2: Temporal Shift)
    public void analyzeByYear() {
        Map<String, Integer> yearCounts = new TreeMap<>();
        for (CTIReport r : reports) {
            if (!r.year.isEmpty()) {
                yearCounts.put(r.year, yearCounts.getOrDefault(r.year, 0) + 1);
            }
        }

        System.out.println("=== Campaign Frequency by Year (Temporal Spread) ===");
        for (Map.Entry<String, Integer> entry : yearCounts.entrySet()) {
            System.out.printf(" Year %s: %d campaigns\n", entry.getKey(), entry.getValue());
        }
        System.out.println();
    }

    // Baseline 3: Keyword / Feature Matching (Simulating Rule-Based TTP/Feature Overlap)
    public void searchReports(String keyword) {
        String query = keyword.toLowerCase();
        System.out.println("=== Search Results for Keyword: \"" + keyword + "\" ===");
        int matches = 0;
        for (CTIReport r : reports) {
            if (r.title.toLowerCase().contains(query) || r.filename.toLowerCase().contains(query) || r.source.toLowerCase().contains(query)) {
                System.out.println(r);
                matches++;
                if (matches >= 10) {
                    System.out.println("... [Output capped at 10 matches for brevity] ...");
                    break;
                }
            }
        }
        if (matches == 0) {
            System.out.println("No matching reports found.");
        }
        System.out.println();
    }

    public static void main(String[] args) {
        APTIntelligenceAnalyzer analyzer = new APTIntelligenceAnalyzer();
        
        // Ensure APTnotes.csv is in the working directory
        String datasetPath = "APTnotes.csv";
        
        System.out.println("--- Research Project 08: Threat Actor Attribution Framework ---");
        analyzer.loadDataset("C:\\Users\\HP\\OneDrive\\TAA_MSI_AP25110070657\\Dataset\\"+datasetPath);
        
        if (!analyzer.reports.isEmpty()) {
            analyzer.analyzeBySource();
            analyzer.analyzeByYear();
            analyzer.searchReports("Operation");
        }
    }
}