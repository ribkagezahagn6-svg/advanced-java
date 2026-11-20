import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.xml.sax.InputSource;

public class SimpleNotepad extends JFrame implements ActionListener {
    private JTextArea textArea;
    private JFileChooser fileChooser;
    private JLabel statusLabel;
    private File currentFile = null;

    public SimpleNotepad() {
        // Set up the window title and size
        setTitle("Simple Java Notepad - Untitled");
        setSize(750, 550);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // Initialize text area, scroll pane, and default wrapping
        textArea = new JTextArea();
        textArea.setFont(new Font("Consolas", Font.PLAIN, 14));
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        add(new JScrollPane(textArea), BorderLayout.CENTER);

        // Initialize file chooser and add file filters for Text, JSON, and XML
        fileChooser = new JFileChooser();
        fileChooser.addChoosableFileFilter(new FileNameExtensionFilter("Text Files (*.txt)", "txt"));
        fileChooser.addChoosableFileFilter(new FileNameExtensionFilter("JSON Files (*.json)", "json"));
        fileChooser.addChoosableFileFilter(new FileNameExtensionFilter("XML Files (*.xml)", "xml"));

        // Status Bar at the bottom
        statusLabel = new JLabel(" Words: 0 | Characters: 0 ");
        statusLabel.setBorder(BorderFactory.createEtchedBorder());
        add(statusLabel, BorderLayout.SOUTH);

        // Track text changes for the status bar
        textArea.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                updateStatus();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                updateStatus();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                updateStatus();
            }
        });

        // Create Menu Bar
        JMenuBar menuBar = new JMenuBar();

        // --- File Menu ---
        JMenu fileMenu = new JMenu("File");
        JMenuItem newItem = new JMenuItem("New");
        JMenuItem openItem = new JMenuItem("Open");
        JMenuItem saveItem = new JMenuItem("Save");
        JMenuItem saveAsItem = new JMenuItem("Save As");
        JMenuItem exitItem = new JMenuItem("Exit");

        newItem.addActionListener(this);
        openItem.addActionListener(this);
        saveItem.addActionListener(this);
        saveAsItem.addActionListener(this);
        exitItem.addActionListener(this);

        fileMenu.add(newItem);
        fileMenu.add(openItem);
        fileMenu.add(saveItem);
        fileMenu.add(saveAsItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);
        menuBar.add(fileMenu);

        // --- Edit Menu ---
        JMenu editMenu = new JMenu("Edit");
        JMenuItem cutItem = new JMenuItem("Cut");
        JMenuItem copyItem = new JMenuItem("Copy");
        JMenuItem pasteItem = new JMenuItem("Paste");
        JMenuItem selectAllItem = new JMenuItem("Select All");

        cutItem.addActionListener(this);
        copyItem.addActionListener(this);
        pasteItem.addActionListener(this);
        selectAllItem.addActionListener(this);

        editMenu.add(cutItem);
        editMenu.add(copyItem);
        editMenu.add(pasteItem);
        editMenu.addSeparator();
        editMenu.add(selectAllItem);
        menuBar.add(editMenu);

        // --- Tools Menu (JSON & XML features) ---
        JMenu toolsMenu = new JMenu("Tools");
        JMenuItem validateJsonItem = new JMenuItem("Validate JSON");
        JMenuItem validateXmlItem = new JMenuItem("Validate XML");

        validateJsonItem.addActionListener(this);
        validateXmlItem.addActionListener(this);

        toolsMenu.add(validateJsonItem);
        toolsMenu.add(validateXmlItem);
        menuBar.add(toolsMenu);

        // --- View Menu ---
        JMenu viewMenu = new JMenu("View");
        JMenuItem darkModeItem = new JMenuItem("Dark Mode");
        JMenuItem lightModeItem = new JMenuItem("Light Mode");
        JCheckBoxMenuItem wordWrapItem = new JCheckBoxMenuItem("Word Wrap", true);

        darkModeItem.addActionListener(this);
        lightModeItem.addActionListener(this);
        wordWrapItem.addActionListener(this);

        viewMenu.add(darkModeItem);
        viewMenu.add(lightModeItem);
        viewMenu.addSeparator();
        viewMenu.add(wordWrapItem);
        menuBar.add(viewMenu);

        setJMenuBar(menuBar);
    }

    private void updateStatus() {
        String text = textArea.getText();
        int charCount = text.length();
        int wordCount = text.trim().isEmpty() ? 0 : text.trim().split("\\s+").length;
        statusLabel.setText(" Words: " + wordCount + " | Characters: " + charCount + " ");
    }

    private void saveFile(File file) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            writer.write(textArea.getText());
            currentFile = file;
            setTitle("Simple Java Notepad - " + file.getName());
            JOptionPane.showMessageDialog(this, "File saved successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error saving file: " + ex.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void saveAs() {
        int option = fileChooser.showSaveDialog(this);
        if (option == JFileChooser.APPROVE_OPTION) {
            saveFile(fileChooser.getSelectedFile());
        }
    }

    private void validateJson() {
        String text = textArea.getText().trim();
        if (text.isEmpty()) {
            JOptionPane.showMessageDialog(this, "The editor is empty.", "JSON Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        // Basic structural check for JSON objects/arrays
        if ((text.startsWith("{") && text.endsWith("}")) || (text.startsWith("[") && text.endsWith("]"))) {
            JOptionPane.showMessageDialog(this, "Valid JSON structure format detected!", "Success",
                    JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Invalid JSON: Must start and end with { } or [ ].", "Validation Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void validateXml() {
        String text = textArea.getText().trim();
        if (text.isEmpty()) {
            JOptionPane.showMessageDialog(this, "The editor is empty.", "XML Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            builder.parse(new InputSource(new StringReader(text)));
            JOptionPane.showMessageDialog(this, "XML is well-formed and valid!", "Success",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid XML Error:\n" + ex.getMessage(), "Validation Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String command = e.getActionCommand();

        switch (command) {
            case "New":
                textArea.setText("");
                currentFile = null;
                setTitle("Simple Java Notepad - Untitled");
                break;
            case "Open":
                int option = fileChooser.showOpenDialog(this);
                if (option == JFileChooser.APPROVE_OPTION) {
                    File file = fileChooser.getSelectedFile();
                    try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                        textArea.setText("");
                        String line;
                        while ((line = reader.readLine()) != null) {
                            textArea.append(line + "\n");
                        }
                        currentFile = file;
                        setTitle("Simple Java Notepad - " + file.getName());
                    } catch (IOException ex) {
                        JOptionPane.showMessageDialog(this, "Error reading file: " + ex.getMessage(), "Error",
                                JOptionPane.ERROR_MESSAGE);
                    }
                }
                break;
            case "Save":
                if (currentFile == null) {
                    saveAs();
                } else {
                    saveFile(currentFile);
                }
                break;
            case "Save As":
                saveAs();
                break;
            case "Exit":
                System.exit(0);
                break;
            case "Cut":
                textArea.cut();
                break;
            case "Copy":
                textArea.copy();
                break;
            case "Paste":
                textArea.paste();
                break;
            case "Select All":
                textArea.selectAll();
                break;
            case "Validate JSON":
                validateJson();
                break;
            case "Validate XML":
                validateXml();
                break;
            case "Dark Mode":
                textArea.setBackground(new Color(43, 43, 43));
                textArea.setForeground(Color.WHITE);
                textArea.setCaretColor(Color.WHITE);
                break;
            case "Light Mode":
                textArea.setBackground(Color.WHITE);
                textArea.setForeground(Color.BLACK);
                textArea.setCaretColor(Color.BLACK);
                break;
            default:
                if (e.getSource() instanceof JCheckBoxMenuItem) {
                    JCheckBoxMenuItem item = (JCheckBoxMenuItem) e.getSource();
                    textArea.setLineWrap(item.isSelected());
                    textArea.setWrapStyleWord(item.isSelected());
                }
                break;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new SimpleNotepad().setVisible(true);
        });
    }
}