package uk.ac.kingston.ku2450100.controller;

import java.io.File;
import java.io.IOException;
import java.security.InvalidParameterException;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;
import javax.imageio.ImageIO;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import uk.ac.kingston.ku2450100.App;
import uk.ac.kingston.ku2450100.model.CsvFileFilter;
import uk.ac.kingston.ku2450100.model.FileUtils;
import uk.ac.kingston.ku2450100.model.ImageFileFilter;
import uk.ac.kingston.ku2450100.model.RowModel;
import uk.ac.kingston.ku2450100.service.CSVParser;
import uk.ac.kingston.ku2450100.service.CVDocumentBuilder;

public class ActionController {

    private App app;
    private CSVParser csvParser;

    public ActionController(App app) {
        this.app = app;
        this.csvParser = new CSVParser();
    }

    public void handleAddButtonPress(String subSectionName) {
        String section = "User";
        if (subSectionName.startsWith("Experience")) {
            section = "Experience";
        }

        String newVariant = (String) JOptionPane.showInputDialog(
            app,
            "New variant:"
        );

        if (!newVariant.isBlank()) {
            app
                .getRowCollection()
                .add(new RowModel(section, subSectionName, newVariant));
            app.rebuild();
        }
    }

    public void handleChangeButtonPress(RowModel variant) {
        String newVariant = (String) JOptionPane.showInputDialog(
            app,
            "Change variant:",
            variant.getVariant()
        );
        if (!newVariant.isBlank()) {
            variant.setVariant(newVariant);
            app.rebuild();
        }
    }

    public void handleDeleteButtonPress(RowModel variant) {
        app.getRowCollection().remove(variant);
        app.rebuild();
    }

    public void handleSelectButtonPress(RowModel variant) {
        List<RowModel> subSectionModels = app
            .getRowCollection()
            .stream()
            .filter(model ->
                model.getSubsection().equals(variant.getSubsection())
            )
            .toList();

        // Ensure all other models are unchecked
        for (RowModel subSectionModel : subSectionModels) {
            subSectionModel.setIsSelected(false);
        }
        variant.setIsSelected(true);
        app.rebuild();
    }

    // Application actions
    public void handleOpenFile() {
        JFileChooser fc = new JFileChooser(".");
        fc.addChoosableFileFilter(new CsvFileFilter());
        fc.setAcceptAllFileFilterUsed(false);
        fc.setFileSelectionMode(JFileChooser.FILES_ONLY);
        if (fc.showOpenDialog(app) == JFileChooser.APPROVE_OPTION) {
            File file = fc.getSelectedFile();

            // Clear existing model
            app.getRowCollection().clear();

            // Load file
            try {
                for (List<String> line : csvParser.fromFile(file)) {
                    // Each line should be at least 3 columns, but can be more
                    // So we loop until we have less than 3, each time creating a copy of RowModel with the same
                    // Section and Sub-Section but different Variant
                    while (line.size() > 2) {
                        app
                            .getRowCollection()
                            .add(
                                new RowModel(
                                    line.get(0),
                                    line.get(1),
                                    line.remove(2)
                                )
                            );
                    }
                }
            } catch (IOException exception) {
                System.err.println(exception);
                JOptionPane.showMessageDialog(
                    app,
                    "There was an error reading the file!",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
                );
            } finally {
                app.rebuild();
            }
        }
    }

    public void handleSaveFile() {
        JFileChooser fc = new JFileChooser(".");
        fc.addChoosableFileFilter(new CsvFileFilter());
        fc.setAcceptAllFileFilterUsed(false);
        fc.setFileSelectionMode(JFileChooser.FILES_ONLY);
        if (fc.showSaveDialog(app) == JFileChooser.APPROVE_OPTION) {
            File file = fc.getSelectedFile();

            try {
                csvParser.writeToFile(
                    file,
                    app
                        .getRowCollection()
                        .stream()
                        .collect(Collectors.groupingBy(e -> e.getSubsection()))
                        .values()
                        .stream()
                        .map(models -> {
                            RowModel firstModel = models.get(0);
                            LinkedList<String> row = new LinkedList<>();
                            row.add(firstModel.getSection());
                            row.add(firstModel.getSubsection());
                            for (RowModel rowModel : models) {
                                row.add(rowModel.getVariant());
                            }
                            return row;
                        })
                        .toList()
                );
            } catch (IOException exception) {
                System.err.println(exception);
                JOptionPane.showMessageDialog(
                    app,
                    "There was an error saving the file!",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }

    public void handleGenerateCV() {
        JFileChooser fc = new JFileChooser(".");
        fc.addChoosableFileFilter(new ImageFileFilter());
        fc.setAcceptAllFileFilterUsed(false);
        fc.setFileSelectionMode(JFileChooser.FILES_ONLY);
        if (fc.showSaveDialog(app) == JFileChooser.APPROVE_OPTION) {
            File file = FileUtils.replaceExtension(fc.getSelectedFile(), "png");

            // Get specific variants
            String title = getSelectedVariant("Title");
            String name = getSelectedVariant("Name");
            String email = getSelectedVariant("Email");
            String position1 = getSelectedVariant("Position 1");
            String position2 = getSelectedVariant("Position 2");

            try {
                CVDocumentBuilder cvGenerator = new CVDocumentBuilder(
                    title,
                    name,
                    email,
                    position1,
                    position2
                );

                ImageIO.write(cvGenerator.captureImage(), "png", file);
            } catch (IOException | InvalidParameterException exception) {
                System.err.println(exception);
                JOptionPane.showMessageDialog(
                    app,
                    "There was an error saving the file!\n" +
                        exception.getLocalizedMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }

    // Helper for getting selected variants by subsection
    private String getSelectedVariant(String subSection) {
        return app
            .getRowCollection()
            .stream()
            .filter(x -> x.getIsSelected())
            .filter(x -> subSection.equals(x.getSubsection()))
            .findFirst()
            .map(RowModel::getVariant)
            .orElse(null);
    }
}
