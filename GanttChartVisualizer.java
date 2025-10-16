import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class GanttChartVisualizer {

    // Main method to create and show the GUI
    public static void createAndShowGui(String projectName, DefaultTableModel tableModel) {
        // Create the main frame for the chart
        JFrame frame = new JFrame("Gantt Chart: " + projectName);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // Create our custom panel that will draw the chart
        GanttChartPanel chartPanel = new GanttChartPanel(tableModel);

        // Add the panel to a scroll pane in case there are many tasks
        JScrollPane scrollPane = new JScrollPane(chartPanel);
        frame.getContentPane().add(scrollPane);

        frame.setSize(900, 600);
        frame.setLocationRelativeTo(null); // Center the window
        frame.setVisible(true);
    }
}

/**
 * A custom panel that manually draws a Gantt chart.
 */
class GanttChartPanel extends JPanel {

    // --- Configuration Constants for Chart Appearance ---
    private static final int TOP_MARGIN = 40;
    private static final int LEFT_MARGIN = 30;
    private static final int RIGHT_MARGIN = 30;
    private static final int BAR_HEIGHT = 25;
    private static final int BAR_PADDING = 15;
    private static final int TASK_NAME_WIDTH = 200; // Space reserved for task names
    private static final int TICK_HEIGHT = 5;

    private final List<Task> tasks = new ArrayList<>();
    private LocalDateTime projectStartDate;
    private LocalDateTime projectEndDate;

    // A simple Task data holder class
    private static class Task {
        String name;
        LocalDateTime start;
        LocalDateTime end;

        Task(String name, LocalDateTime start, LocalDateTime end) {
            this.name = name;
            this.start = start;
            this.end = end;
        }
    }

    public GanttChartPanel(DefaultTableModel tableModel) {
        parseTasks(tableModel);
        // Set the preferred size of the panel to ensure scrollbars appear if needed
        int preferredHeight = TOP_MARGIN * 2 + tasks.size() * (BAR_HEIGHT + BAR_PADDING);
        setPreferredSize(new Dimension(800, preferredHeight));
    }

    private void parseTasks(DefaultTableModel tableModel) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd+HHmm");

        for (int i = 0; i < tableModel.getRowCount(); i++) {
            try {
                String name = (String) tableModel.getValueAt(i, 1);
                String startStr = (String) tableModel.getValueAt(i, 2);
                String endStr = (String) tableModel.getValueAt(i, 3);

                LocalDateTime start = LocalDateTime.parse(startStr, formatter);
                LocalDateTime end = LocalDateTime.parse(endStr, formatter);

                tasks.add(new Task(name, start, end));

                // Update overall project start and end dates
                if (projectStartDate == null || start.isBefore(projectStartDate)) {
                    projectStartDate = start;
                }
                if (projectEndDate == null || end.isAfter(projectEndDate)) {
                    projectEndDate = end;
                }
            } catch (DateTimeParseException e) {
                System.err.println("Skipping row due to date parsing error: " + e.getMessage());
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (tasks.isEmpty()) {
            g.drawString("No task data to display.", 20, 20);
            return;
        }

        Graphics2D g2d = (Graphics2D) g;
        // Use anti-aliasing for smoother lines and text
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int panelWidth = getWidth();
        int chartAreaWidth = panelWidth - LEFT_MARGIN - RIGHT_MARGIN - TASK_NAME_WIDTH;

        // --- Draw Timeline Header ---
        long totalProjectDays = ChronoUnit.DAYS.between(projectStartDate, projectEndDate) + 1;
        double pixelsPerDay = (double) chartAreaWidth / totalProjectDays;

        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("SansSerif", Font.PLAIN, 10));

        // Draw date markers (e.g., every 7 days)
        int timelineY = TOP_MARGIN - 10;
        for (int i = 0; i <= totalProjectDays; i += 7) {
            int x = LEFT_MARGIN + TASK_NAME_WIDTH + (int)(i * pixelsPerDay);
            g2d.drawLine(x, timelineY, x, timelineY + TICK_HEIGHT);
            String dateLabel = projectStartDate.plusDays(i).format(DateTimeFormatter.ofPattern("MMM d"));
            g2d.drawString(dateLabel, x - 10, timelineY - 5);
        }

        // --- Draw Tasks ---
        g2d.setFont(new Font("SansSerif", Font.PLAIN, 12));
        Color[] taskColors = {
                new Color(116, 185, 255), new Color(85, 239, 196), new Color(253, 121, 168),
                new Color(255, 229, 142), new Color(162, 155, 254)
        };

        for (int i = 0; i < tasks.size(); i++) {
            Task task = tasks.get(i);
            int y = TOP_MARGIN + i * (BAR_HEIGHT + BAR_PADDING);

            // Draw task name
            g2d.setColor(Color.BLACK);
            g2d.drawString(task.name, LEFT_MARGIN, y + (BAR_HEIGHT / 2) + 5);

            // Calculate bar position and width
            long daysFromStart = ChronoUnit.DAYS.between(projectStartDate, task.start);
            long taskDurationDays = ChronoUnit.DAYS.between(task.start, task.end);
            if (taskDurationDays < 1) taskDurationDays = 1; // Ensure bar is at least visible

            int barX = LEFT_MARGIN + TASK_NAME_WIDTH + (int) (daysFromStart * pixelsPerDay);
            int barWidth = (int) (taskDurationDays * pixelsPerDay);

            // Draw the task bar
            g2d.setColor(taskColors[i % taskColors.length]); // Cycle through colors
            g2d.fillRoundRect(barX, y, barWidth, BAR_HEIGHT, 10, 10);

            // Draw an outline for the bar
            g2d.setColor(Color.DARK_GRAY);
            g2d.drawRoundRect(barX, y, barWidth, BAR_HEIGHT, 10, 10);
        }
    }
}