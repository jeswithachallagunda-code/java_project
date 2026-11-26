/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package javaapplication4;

/**
 *
 * @author HP
 */
import java.awt.*;
import java.util.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Threat Actor Attribution System
 * A complete Java AWT/Swing implementation demonstrating Multi-Source Intelligence
 * probabilistic ranking, TTP overlap, and uncertainty-aware decision making.
 */
public class ThreatAttributionApp extends JFrame {

// Data Models
        private DefaultTableModel resultTableModel;
    private JTextArea logTextArea;
    
    // Input Fields
    private JTextField incidentIdField;
    private JTextField malwareField;
    private JTextField ttpField;
    private JTextField infraField;
    private JCheckBox abstainCheckBox;
    private JSpinner confidenceSpinner;

    // Mock Database of Known Threat Actors (STIX / APTnotes features)
    private final java.util.List<ThreatActorProfile> actorDatabase = new ArrayList<>();

    public ThreatAttributionApp() {
        setTitle("Cyber Threat Intelligence - Multi-Source Actor Attribution");
        setSize(1050, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        initializeDatabase();
        initComponents();
    }

    private void initializeDatabase() {
        actorDatabase.add(new ThreatActorProfile(
            "APT29 (Cozy Bear)", 
            new String[]{"SUNBURST", "Cobalt Strike", "TEARDROP"},
            new String[]{"T1566.001", "T1078", "T1021.002", "T1047"},
            new String[]{"185.220.101.5", "cdn.jsdelivr-update.com"},
            0.85
        ));
        actorDatabase.add(new ThreatActorProfile(
            "APT28 (Fancy Bear)", 
            new String[]{"X-Agent", "Drovorub", "Zebrocy"},
            new String[]{"T1566.002", "T1098", "T1082", "T1059.001"},
            new String[]{"45.154.255.10", "update-microsoft-services.com"},
            0.80
        ));
        actorDatabase.add(new ThreatActorProfile(
            "Lazarus Group", 
            new String[]{"Manuscrypt", "FALLCHILL", "Brambul"},
            new String[]{"T1204.002", "T1053.005", "T1105", "T1486"},
            new String[]{"175.45.176.2", "koreainfosec-edu.org"},
            0.75
        ));
        actorDatabase.add(new ThreatActorProfile(
            "APT41 (Wicked Panda)", 
            new String[]{"HIGHNOON", "ShadowPad", "MESSAGETAP"},
            new String[]{"T1190", "T1055", "T1078.004", "T1027"},
            new String[]{"103.145.14.8", "dns.cloud-flare-dns.net"},
            0.78
        ));
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));


        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(30, 41, 59));
        headerPanel.setBorder(new EmptyBorder(15, 20, 15, 20));
        
        JLabel titleLabel = new JLabel("Multi-Source Intelligence Threat Attribution Engine");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        
        JLabel subtitleLabel = new JLabel("Probabilistic matching, TTP overlap, & uncertainty-aware abstention framework");
        subtitleLabel.setForeground(new Color(148, 163, 184));
        subtitleLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        
        headerPanel.add(titleLabel, BorderLayout.NORTH);
        headerPanel.add(subtitleLabel, BorderLayout.SOUTH);
        add(headerPanel, BorderLayout.NORTH);

        // Center SplitPane for Form Controls and Results
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(420);
        splitPane.setResizeWeight(0.4);

        // Left Panel: Incident Evidence Ingestion
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(203, 213, 225)), 
            " Observed Incident Evidence ", 
            0, 0, new Font("SansSerif", Font.BOLD, 12), new Color(15, 23, 42)
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Incident ID:"), gbc);
        gbc.gridx = 1; gbc.gridy = row++;
        incidentIdField = new JTextField("INC-2026-9041", 18);
        formPanel.add(incidentIdField, gbc);

        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Malware (comma separated):"), gbc);
        gbc.gridx = 1; gbc.gridy = row++;
        malwareField = new JTextField("SUNBURST, Cobalt Strike", 18);
        formPanel.add(malwareField, gbc);

        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Observed TTPs (ATT&CK):"), gbc);
        gbc.gridx = 1; gbc.gridy = row++;
        ttpField = new JTextField("T1566.001, T1078, T1021.002", 18);
        formPanel.add(ttpField, gbc);

        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Infrastructure/IPs/Domains:"), gbc);
        gbc.gridx = 1; gbc.gridy = row++;
        infraField = new JTextField("185.220.101.5", 18);
        formPanel.add(infraField, gbc);

        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Abstention Threshold:"), gbc);
        gbc.gridx = 1; gbc.gridy = row++;
        confidenceSpinner = new JSpinner(new SpinnerNumberModel(0.40, 0.10, 0.90, 0.05));
        formPanel.add(confidenceSpinner, gbc);

        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Enable Uncertainty Abstain:"), gbc);
        gbc.gridx = 1; gbc.gridy = row++;
        abstainCheckBox = new JCheckBox("Abstain if max confidence < threshold", true);
        formPanel.add(abstainCheckBox, gbc);

        leftPanel.add(formPanel);
        leftPanel.add(Box.createVerticalStrut(10));

        // Action Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JButton runButton = new JButton("Run Multi-Source Attribution");
        runButton.setBackground(new Color(15, 23, 42));
        runButton.setForeground(Color.WHITE);
        runButton.setFocusPainted(false);
        runButton.setFont(new Font("SansSerif", Font.BOLD, 12));
        
        JButton resetButton = new JButton("Reset Form");
        resetButton.setFocusPainted(false);

        buttonPanel.add(runButton);
        buttonPanel.add(resetButton);
        leftPanel.add(buttonPanel);

        // Loaded Threat Actor Profiles Table
        JPanel dbPanel = new JPanel(new BorderLayout());
        dbPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(203, 213, 225)), 
            " Known Threat Actor Profiles (STIX/APTnotes) ", 
            0, 0, new Font("SansSerif", Font.BOLD, 12), new Color(15, 23, 42)
        ));
        
        String[] actorCols = {"Actor Name", "Source Reliability"};
        Object[][] actorData = new Object[actorDatabase.size()][2];
        for(int i=0; i<actorDatabase.size(); i++) {
            actorData[i][0] = actorDatabase.get(i).name;
            actorData[i][1] = actorDatabase.get(i).sourceReliability;
        }
        JTable actorTable = new JTable(new DefaultTableModel(actorData, actorCols));
        dbPanel.add(new JScrollPane(actorTable), BorderLayout.CENTER);
        leftPanel.add(dbPanel);

        splitPane.setLeftComponent(leftPanel);

        // Right Panel: Results & Audit Console
        JPanel rightPanel = new JPanel(new BorderLayout(5, 5));
        rightPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        String[] resultCols = {"Rank", "Candidate Threat Actor", "Jaccard TTP", "Malware Match", "Confidence Score", "Attribution Status"};
        resultTableModel = new DefaultTableModel(resultCols, 0);
        JTable resultTable = new JTable(resultTableModel);
        //resultTable.setFillsViewportWidth(true);
        
        JScrollPane resultScroll = new JScrollPane(resultTable);
        resultScroll.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(203, 213, 225)), 
            " Probabilistic Candidate Ranking & Attribution Results ", 
            0, 0, new Font("SansSerif", Font.BOLD, 12), new Color(15, 23, 42)
        ));
        rightPanel.add(resultScroll, BorderLayout.CENTER);

        logTextArea = new JTextArea(8, 40);
        logTextArea.setEditable(false);
        logTextArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        logTextArea.setBackground(new Color(248, 250, 252));
        JScrollPane logScroll = new JScrollPane(logTextArea);
        logScroll.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(203, 213, 225)), 
            " Evidence Audit Trail & Uncertainty Rationale ", 
            0, 0, new Font("SansSerif", Font.BOLD, 12), new Color(15, 23, 42)
        ));
        rightPanel.add(logScroll, BorderLayout.SOUTH);

        splitPane.setRightComponent(rightPanel);
        add(splitPane, BorderLayout.CENTER);

        // Listeners
        runButton.addActionListener(e -> executeAttribution());
        resetButton.addActionListener(e -> {
            incidentIdField.setText("INC-2026-9999");
            malwareField.setText("");
            ttpField.setText("");
            infraField.setText("");
            resultTableModel.setRowCount(0);
            logTextArea.setText("Form reset. Ready for new incident ingestion.\n");
        });

        executeAttribution();
    }

    private void executeAttribution() {
        resultTableModel.setRowCount(0);
        logTextArea.setText("");

        String incId = incidentIdField.getText().trim();
        Set<String> observedMalware = parseCommaSeparated(malwareField.getText());
        Set<String> observedTTPs = parseCommaSeparated(ttpField.getText());
        Set<String> observedInfra = parseCommaSeparated(infraField.getText());
        
        double abstentionThreshold = (Double) confidenceSpinner.getValue();
        boolean enableAbstain = abstainCheckBox.isSelected();

        logTextArea.append(String.format("[%s] Beginning multi-source intelligence correlation for incident %s...\n", 
            new java.util.Date(), incId));
        logTextArea.append(String.format("Features extracted -> TTPs: %s | Malware: %s | Infra: %s\n\n", 
            observedTTPs, observedMalware, observedInfra));

        java.util.List<ScoredCandidate> scoredList = new ArrayList<>();

        for (ThreatActorProfile actor : actorDatabase) {
            double ttpJaccard = calculateJaccard(observedTTPs, actor.ttps);
            double malwareOverlap = calculateOverlap(observedMalware, actor.malware);
            double infraMatch = calculateOverlap(observedInfra, actor.infrastructure);

            // Weighted multi-source evidence fusion
            double combinedScore = (0.50 * ttpJaccard) + (0.35 * malwareOverlap) + (0.15 * infraMatch);
            double finalConfidence = combinedScore * actor.sourceReliability;

            scoredList.add(new ScoredCandidate(actor.name, ttpJaccard, malwareOverlap, finalConfidence));
        }

        scoredList.sort((a, b) -> Double.compare(b.confidence, a.confidence));

        int rank = 1;
        ScoredCandidate topCandidate = scoredList.get(0);
        boolean abstained = false;

        if (enableAbstain && topCandidate.confidence < abstentionThreshold) {
            abstained = true;
            logTextArea.append(String.format("--> UNCERTAINTY ALERT: Top candidate confidence (%.2f) is below abstention threshold (%.2f).\n", 
                topCandidate.confidence, abstentionThreshold));
            logTextArea.append("--> System ABSTAINS from definitive attribution due to insufficient or ambiguous multi-source evidence.\n\n");
        }

        for (ScoredCandidate sc : scoredList) {
            String status;
            if (abstained) {
                status = "ABSTAINED (Weak Evidence)";
            } else if (rank == 1) {
                status = "PRIMARY ATTRIBUTION";
            } else {
                status = "Alternate Candidate";
            }

            resultTableModel.addRow(new Object[]{
                rank++,
                sc.actorName,
                String.format("%.3f", sc.ttpJaccard),
                String.format("%.3f", sc.malwareOverlap),
                String.format("%.3f", sc.confidence),
                status
            });

            logTextArea.append(String.format("Candidate: %-28s | TTP Jaccard: %.2f | Malware Overlap: %.2f | Final Confidence: %.2f\n",
                sc.actorName, sc.ttpJaccard, sc.malwareOverlap, sc.confidence));
        }

        logTextArea.append("\nAttribution analysis complete. Source provenance and uncertainty rules applied successfully.\n");
    }

    private Set<String> parseCommaSeparated(String text) {
        Set<String> set = new HashSet<>();
        if (text == null || text.trim().isEmpty()) return set;
        String[] parts = text.split(",");
        for (String p : parts) {
            String trimmed = p.trim();
            if (!trimmed.isEmpty()) set.add(trimmed);
        }
        return set;
    }

    private double calculateJaccard(Set<String> set1, Set<String> set2) {
        if (set1.isEmpty() || set2.isEmpty()) return 0.0;
        Set<String> intersection = new HashSet<>(set1);
        intersection.retainAll(set2);
        Set<String> union = new HashSet<>(set1);
        union.addAll(set2);
        return (double) intersection.size() / union.size();
    }

    private double calculateOverlap(Set<String> set1, Set<String> set2) {
        if (set1.isEmpty() || set2.isEmpty()) return 0.0;
        Set<String> intersection = new HashSet<>(set1);
        intersection.retainAll(set2);
        return (double) intersection.size() / set1.size();
    }

    private static class ThreatActorProfile {
        String name;
        Set<String> malware;
        Set<String> ttps;
        Set<String> infrastructure;
        double sourceReliability;

        public ThreatActorProfile(String name, String[] malware, String[] ttps, String[] infra, double reliability) {
            this.name = name;
            this.malware = new HashSet<>(Arrays.asList(malware));
            this.ttps = new HashSet<>(Arrays.asList(ttps));
            this.infrastructure = new HashSet<>(Arrays.asList(infra));
            this.sourceReliability = reliability;
        }
    }

    private static class ScoredCandidate {
        String actorName;
        double ttpJaccard;
        double malwareOverlap;
        double confidence;

        public ScoredCandidate(String actorName, double ttpJaccard, double malwareOverlap, double confidence) {
            this.actorName = actorName;
            this.ttpJaccard = ttpJaccard;
            this.malwareOverlap = malwareOverlap;
            this.confidence = confidence;
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ClassNotFoundException | IllegalAccessException | InstantiationException | UnsupportedLookAndFeelException ignored) {}

        SwingUtilities.invokeLater(() -> {
            new ThreatAttributionApp().setVisible(true);
        });
    }
}

