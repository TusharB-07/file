import com.formdev.flatlaf.FlatDarkLaf;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.util.Arrays;

public class FileOrganizerUI extends JFrame {

    private JTextField folderPathField;
    private JTextArea logArea;
    private JButton browseButton, organizeButton;
    private JProgressBar progressBar;
    private JList<String> fileList;
    private DefaultListModel<String> listModel;

    public FileOrganizerUI() {
        // Apply FlatLaf Dark theme
        try {
            UIManager.setLookAndFeel(new FlatDarkLaf());
        } catch (UnsupportedLookAndFeelException e) {
            e.printStackTrace();
        }

        setTitle("File Organizer");
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Center the window

        // Main panel with BorderLayout
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        setContentPane(mainPanel);

        // Header Panel for title and folder selection
        JPanel headerPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        JLabel titleLabel = new JLabel("File Organizer");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        headerPanel.add(titleLabel, BorderLayout.NORTH);

        JPanel folderSelectionPanel = new JPanel(new BorderLayout(5, 5));
        headerPanel.add(folderSelectionPanel, BorderLayout.CENTER);

        folderPathField = new JTextField();
        folderPathField.setEditable(false);
        folderSelectionPanel.add(folderPathField, BorderLayout.CENTER);

        browseButton = new JButton("Browse...");
        folderSelectionPanel.add(browseButton, BorderLayout.EAST);

        // Center panel with a split pane for file list and logs
        listModel = new DefaultListModel<>();
        fileList = new JList<>(listModel);
        JScrollPane fileListScrollPane = new JScrollPane(fileList);
        fileListScrollPane.setBorder(BorderFactory.createTitledBorder("Files in Directory"));

        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane logScrollPane = new JScrollPane(logArea);
        logScrollPane.setBorder(BorderFactory.createTitledBorder("Log"));

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, fileListScrollPane, logScrollPane);
        splitPane.setResizeWeight(0.5);
        mainPanel.add(splitPane, BorderLayout.CENTER);


        // Footer Panel for progress bar and organize button
        JPanel footerPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.add(footerPanel, BorderLayout.SOUTH);

        progressBar = new JProgressBar();
        progressBar.setIndeterminate(true); // Use indeterminate progress bar
        progressBar.setVisible(false); // Hide it initially
        footerPanel.add(progressBar, BorderLayout.CENTER);

        organizeButton = new JButton("Organize Files");
        footerPanel.add(organizeButton, BorderLayout.EAST);

        // Add Action Listeners
        browseButton.addActionListener(new BrowseButtonListener());
        organizeButton.addActionListener(new OrganizeButtonListener());
    }

    private class BrowseButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
            int option = fileChooser.showOpenDialog(FileOrganizerUI.this);
            if (option == JFileChooser.APPROVE_OPTION) {
                File selectedFolder = fileChooser.getSelectedFile();
                folderPathField.setText(selectedFolder.getAbsolutePath());
                updateFileList(selectedFolder);
            }
        }
    }

    private void updateFileList(File directory) {
        listModel.clear();
        File[] files = directory.listFiles();
        if (files != null) {
            Arrays.sort(files);
            for (File file : files) {
                if (file.isDirectory()) {
                    listModel.addElement("[Folder] " + file.getName());
                } else {
                    listModel.addElement(file.getName());
                }
            }
        }
    }

    private class OrganizeButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String folderPath = folderPathField.getText();
            if (folderPath.isEmpty()) {
                JOptionPane.showMessageDialog(FileOrganizerUI.this,
                        "Please select a folder first.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Disable buttons and show progress bar
            browseButton.setEnabled(false);
            organizeButton.setEnabled(false);
            logArea.setText("");
            progressBar.setVisible(true);

            // Create a SwingWorker to run the Python script in the background
            new OrganizerWorker(folderPath).execute();
        }
    }

    private class OrganizerWorker extends SwingWorker<Void, String> {
        private final String folderPath;

        public OrganizerWorker(String folderPath) {
            this.folderPath = folderPath;
        }

        @Override
        protected Void doInBackground() throws Exception {
            ProcessBuilder pb = new ProcessBuilder("python", "organizer.py", folderPath);
            pb.redirectErrorStream(true);
            Process process = pb.start();

            try (var reader = new java.io.BufferedReader(new java.io.InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    publish(line);
                }
            }
            process.waitFor();
            return null;
        }

        @Override
        protected void process(java.util.List<String> chunks) {
            for (String line : chunks) {
                logArea.append(line + "\n");
            }
        }

        @Override
        protected void done() {
            // Re-enable buttons and hide progress bar
            browseButton.setEnabled(true);
            organizeButton.setEnabled(true);
            progressBar.setVisible(false);

            // Refresh file list
            updateFileList(new File(folderPath));

            JOptionPane.showMessageDialog(FileOrganizerUI.this,
                    "File organization complete!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }
}
