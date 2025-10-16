import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public class AnalysisDialog extends JDialog {

    private final DefaultTableModel tableModel;

    public AnalysisDialog(Frame owner, DefaultTableModel model) {
        super(owner, "Project Analysis", true); // true for modal
        this.tableModel = model;

        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        setBounds(150, 150, 450, 350);

        JPanel contentPanel = new JPanel(new BorderLayout(10, 10));
        contentPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // --- Radio Button Panel ---
        JPanel radioPanel = new JPanel();
        radioPanel.setLayout(new BoxLayout(radioPanel, BoxLayout.Y_AXIS));
        radioPanel.setBorder(BorderFactory.createTitledBorder("Analyze:"));

        ButtonGroup analysisGroup = new ButtonGroup();
        String[] options = {
                "Project completion time and duration",
                "Overlapping tasks",
                "Resources and teams",
                "Effort breakdown: Resource-wise"
        };

        for (String option : options) {
            JRadioButton radioButton = new JRadioButton(option);
            radioButton.setActionCommand(option);
            analysisGroup.add(radioButton);
            radioPanel.add(radioButton);
        }
        // Set a default selection
        analysisGroup.getElements().nextElement().setSelected(true);

        // --- Result Area ---
        JTextArea resultArea = new JTextArea("Results will be shown here...");
        resultArea.setEditable(false);
        resultArea.setLineWrap(true);
        resultArea.setWrapStyleWord(true);
        JScrollPane resultScrollPane = new JScrollPane(resultArea);

        // --- Button to run analysis ---
        JButton runButton = new JButton("Run Analysis");
        runButton.addActionListener(e -> {
            String selectedOption = analysisGroup.getSelection().getActionCommand();
            String result = performAnalysis(selectedOption);
            resultArea.setText(result);
        });

        contentPanel.add(radioPanel, BorderLayout.NORTH);
        contentPanel.add(resultScrollPane, BorderLayout.CENTER);
        contentPanel.add(runButton, BorderLayout.SOUTH);

        setContentPane(contentPanel);
    }

    /**
     * Placeholder for analysis logic from Assignment-1.
     * Currently implements the duration calculation as a demo.
     */
    private String performAnalysis(String choice) {
        StringBuilder result = new StringBuilder("--- Analysis for: " + choice + " ---\n\n");

        if (choice.equals("Project completion time and duration")) {
            try {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd+HHmm");
                LocalDateTime overallStart = null;
                LocalDateTime overallEnd = null;

                for (int i = 0; i < tableModel.getRowCount(); i++) {
                    String startStr = (String) tableModel.getValueAt(i, 2);
                    String endStr = (String) tableModel.getValueAt(i, 3);

                    LocalDateTime currentStart = LocalDateTime.parse(startStr, formatter);
                    LocalDateTime currentEnd = LocalDateTime.parse(endStr, formatter);

                    if (overallStart == null || currentStart.isBefore(overallStart)) {
                        overallStart = currentStart;
                    }
                    if (overallEnd == null || currentEnd.isAfter(overallEnd)) {
                        overallEnd = currentEnd;
                    }
                }

                if (overallStart != null && overallEnd != null) {
                    long durationDays = ChronoUnit.DAYS.between(overallStart, overallEnd);
                    result.append("Project Start: ").append(overallStart.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))).append("\n");
                    result.append("Project End:   ").append(overallEnd.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))).append("\n");
                    result.append("Total Duration: ").append(durationDays).append(" days");
                } else {
                    result.append("No valid dates found to calculate duration.");
                }

            } catch (Exception e) {
                return "Error parsing dates. Please ensure they are in 'yyyyMMdd+HHmm' format.";
            }
        } else {
            result.append("Analysis logic for this option needs to be implemented based on Assignment-1.");
        }

        return result.toString();
    }
}