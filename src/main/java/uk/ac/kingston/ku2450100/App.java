package uk.ac.kingston.ku2450100;

import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import uk.ac.kingston.ku2450100.controller.ActionController;
import uk.ac.kingston.ku2450100.model.RowModel;
import uk.ac.kingston.ku2450100.view.SubSectionPanel;

/**
 * Hello world!
 */
public class App extends JFrame {

    List<RowModel> rowCollection;
    ActionController actionController;
    List<SubSectionPanel> panels;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new App().setVisible(true);
        });
    }

    public App() {
        rowCollection = new ArrayList<RowModel>();
        actionController = new ActionController(this);
        panels = new ArrayList<SubSectionPanel>();

        setTitle("Simple CV Builder");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Menu bar
        setJMenuBar(createMenuBar());

        //  Nested Tabs:
        // User > Name, Title, Email
        // Experience > Experience 1, Experience 2
        JTabbedPane topTabbedPane = new JTabbedPane();
        JTabbedPane userTabbedPane = new JTabbedPane();
        JTabbedPane experienceTabbedPane = new JTabbedPane();

        // Create SubSections, pass filtered list, this is our "ViewModel"
        SubSectionPanel titlePanel = createSubSectionPanel("Title");
        SubSectionPanel namePanel = createSubSectionPanel("Name");
        SubSectionPanel emailPanel = createSubSectionPanel("Email");
        SubSectionPanel position1Panel = createSubSectionPanel("Position 1");
        SubSectionPanel position2Panel = createSubSectionPanel("Position 2");

        // Save for later
        panels.add(titlePanel);
        panels.add(namePanel);
        panels.add(emailPanel);
        panels.add(position1Panel);
        panels.add(position2Panel);

        // Add to tabs
        userTabbedPane.add("Title", titlePanel);
        userTabbedPane.add("Name", namePanel);
        userTabbedPane.add("Email", emailPanel);
        experienceTabbedPane.add("Position 1", position1Panel);
        experienceTabbedPane.add("Position 2", position2Panel);

        // Add to top level tabs
        topTabbedPane.add("User", userTabbedPane);
        topTabbedPane.add("Experience", experienceTabbedPane);

        // Add to window
        add(topTabbedPane);
    }

    // Create and return menu bar
    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("File");
        JMenu cvMenu = new JMenu("CV");

        JMenuItem openFileItem = new JMenuItem("Open file");
        JMenuItem saveFileItem = new JMenuItem("Save file");
        JMenuItem generateCVItem = new JMenuItem("Generate CV");

        openFileItem.addActionListener(e -> {
            actionController.handleOpenFile();
        });

        saveFileItem.addActionListener(e -> {
            actionController.handleSaveFile();
        });

        generateCVItem.addActionListener(e -> {
            actionController.handleGenerateCV();
        });

        fileMenu.add(openFileItem);
        fileMenu.add(saveFileItem);
        cvMenu.add(generateCVItem);
        menuBar.add(fileMenu);
        menuBar.add(cvMenu);
        return menuBar;
    }

    // Create panel, add it to the list and attach events
    private SubSectionPanel createSubSectionPanel(String sectionName) {
        SubSectionPanel newPanel = new SubSectionPanel(
            sectionName,
            rowCollection
                .stream()
                .filter((RowModel row) ->
                    row.getSubsection().equals(sectionName)
                )
                .toList()
        );

        panels.add(newPanel);

        // Attach events
        newPanel.addCreateListener(vModel ->
            actionController.handleAddButtonPress(vModel)
        );
        newPanel.addSelectListener(vModel ->
            actionController.handleSelectButtonPress(vModel)
        );
        newPanel.addChangeListener(vModel ->
            actionController.handleChangeButtonPress(vModel)
        );
        newPanel.addDeleteListener(vModel ->
            actionController.handleDeleteButtonPress(vModel)
        );

        return newPanel;
    }

    public void rebuild() {
        for (SubSectionPanel panel : panels) {
            panel.setViewModel(
                rowCollection
                    .stream()
                    .filter((RowModel row) ->
                        row.getSubsection().equals(panel.getSubSectionName())
                    )
                    .toList()
            );
        }
    }

    public List<RowModel> getRowCollection() {
        return rowCollection;
    }
}
