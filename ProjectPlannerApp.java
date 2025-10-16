import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.Vector;

public class ProjectPlannerApp {

    private JFrame frame;
    private JTable taskTable;
    private DefaultTableModel tableModel;
    private JTextField projectNameField;

    public static void main(String[] args) {
        // Run the GUI creation on the Event Dispatch Thread for thread safety
        EventQueue.invokeLater(() -> {
            try {
                ProjectPlannerApp window = new ProjectPlannerApp();
                window.frame.setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    public ProjectPlannerApp() {
        initialize();
        loadSampleData();
    }

    private void initialize() {
        // --- Main Frame Setup ---
        frame = new JFrame("Project Planning Application");
        frame.setBounds(100, 100, 900, 600);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.getContentPane().setLayout(new BorderLayout(0, 0));

        // --- Top Control Panel ---
        JPanel topPanel = new JPanel(new BorderLayout());

        // Menu-like buttons and project name
        JPanel fileControlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton newButton = new JButton("New");
        JButton saveButton = new JButton("Save");
        JButton closeButton = new JButton("Close");
        projectNameField = new JTextField(25);
        fileControlPanel.add(newButton);
        fileControlPanel.add(saveButton);
        fileControlPanel.add(closeButton);
        fileControlPanel.add(new JLabel("     Project:"));
        fileControlPanel.add(projectNameField);

        // Action buttons
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton uploadButton = new JButton("Upload Tasks");
        JButton analyzeButton = new JButton("Analyze");
        JButton visualizeButton = new JButton("Visualize");
        actionPanel.add(uploadButton);
        actionPanel.add(analyzeButton);
        actionPanel.add(visualizeButton);

        topPanel.add(fileControlPanel, BorderLayout.NORTH);
        topPanel.add(actionPanel, BorderLayout.SOUTH);
        frame.getContentPane().add(topPanel, BorderLayout.NORTH);

        // --- Table for Task Data ---
        String[] columnNames = {"Id", "Task", "Start", "End", "Dependencies", "Resources"};
        tableModel = new DefaultTableModel(columnNames, 0);
        taskTable = new JTable(tableModel);
        taskTable.setFillsViewportHeight(true);
        taskTable.setRowHeight(25);

        JScrollPane scrollPane = new JScrollPane(taskTable);
        frame.getContentPane().add(scrollPane, BorderLayout.CENTER);

        // --- Add Action Listeners ---
        newButton.addActionListener(this::newProject);
        closeButton.addActionListener(e -> frame.dispose());
        uploadButton.addActionListener(this::uploadTasks);
        analyzeButton.addActionListener(this::openAnalysisDialog);
        visualizeButton.addActionListener(this::visualizeGanttChart);

        // Placeholder for save button
        saveButton.addActionListener(e ->
                JOptionPane.showMessageDialog(frame, "Save functionality not implemented.", "Info", JOptionPane.INFORMATION_MESSAGE));
    }

    private void loadSampleData() {
        projectNameField.setText("Sample Academic Program");
        String[][] sampleData = {
                {"1", "Initial research and analysis", "20250915+0800", "20251010+1800", "", "Ahmed*, Ayesha*, Mariam"},
                {"2", "Develop program content and materials", "20251013+0800", "20251031+1159", "1", "Ayesha*, Mariam"},
                {"3", "Infrastructure planning", "20251013+0800", "20251017+1800", "1", "Ahmed"},
                {"4", "Infrastructure setup and review", "20251020+0800", "20251031+1800", "3", "Ahmed"},
                {"5", "Program rollout", "20251103+0900", "20251215+1700", "2, 4", "Ahmed*, Mariam"}
        };
        for (String[] row : sampleData) {
            tableModel.addRow(row);
        }
    }

    private void newProject(ActionEvent e) {
        projectNameField.setText("");
        tableModel.setRowCount(0); // Clear all rows from the table
        JOptionPane.showMessageDialog(frame, "Cleared all data. Ready for a new project.");
    }

    private void uploadTasks(ActionEvent e) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Select a CSV file to upload");
        int result = fileChooser.showOpenDialog(frame);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            try (BufferedReader reader = new BufferedReader(new FileReader(selectedFile))) {
                tableModel.setRowCount(0); // Clear existing data
                String line;
                // Skip header if present (optional)
                // reader.readLine(); 
                while ((line = reader.readLine()) != null) {
                    String[] data = line.split(","); // Assuming comma-separated values
                    tableModel.addRow(data);
                }
                JOptionPane.showMessageDialog(frame, "Tasks uploaded successfully!");
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(frame, "Error reading file: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void openAnalysisDialog(ActionEvent e) {
        if (tableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(frame, "No project data to analyze.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        // Pass the main frame and table model to the dialog
        AnalysisDialog dialog = new AnalysisDialog(frame, tableModel);
        dialog.setVisible(true);
    }

    private void visualizeGanttChart(ActionEvent e) {
        if (tableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(frame, "No project data to visualize.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        // Pass the project name and table model to the visualizer
        String projectName = projectNameField.getText();
        GanttChartVisualizer.createAndShowGui(projectName, tableModel);
    }
}