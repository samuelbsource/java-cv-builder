package uk.ac.kingston.ku2450100.view;

import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import uk.ac.kingston.ku2450100.model.RowModel;

public class SubSectionPanel extends JPanel {

    private List<RowModel> viewModel;
    private List<VariantPanel> panels;
    private ButtonGroup buttonGroup;
    private JPanel containerPanel;

    private String subSectionName;

    private List<Consumer<String>> createListeners;
    private List<Consumer<RowModel>> selectListeners;
    private List<Consumer<RowModel>> changeListeners;
    private List<Consumer<RowModel>> deleteListeners;

    public SubSectionPanel(String subSectionName, List<RowModel> viewModel) {
        this.subSectionName = subSectionName;

        // Layout is button at the buttom, list of variants in the middle
        setLayout(new BorderLayout(64, 0));
        containerPanel = new ScrollableListPanel();
        containerPanel.setLayout(
            new BoxLayout(containerPanel, BoxLayout.Y_AXIS)
        );
        add(new JScrollPane(containerPanel), BorderLayout.CENTER);

        createListeners = new ArrayList<>();
        selectListeners = new ArrayList<>();
        deleteListeners = new ArrayList<>();
        changeListeners = new ArrayList<>();

        // Add button
        JButton button = new JButton("Add");
        add(button, BorderLayout.PAGE_END);

        // Button group
        buttonGroup = new ButtonGroup();
        panels = new ArrayList<VariantPanel>();

        button.addActionListener(e -> {
            for (Consumer<String> listener : createListeners) {
                listener.accept(subSectionName);
            }
        });

        // Set model
        this.setViewModel(viewModel);
    }

    public String getSubSectionName() {
        return subSectionName;
    }

    public void setViewModel(List<RowModel> newViewModel) {
        if (viewModel != null) {
            // Reconcile
            int iterations = Math.min(viewModel.size(), newViewModel.size());
            int diff = newViewModel.size() - viewModel.size();
            for (int i = 0; i < iterations; i++) {
                panels.get(i).setViewModel(newViewModel.get(i));
            }

            // if diff is more than 0, then we need to create some rows
            // if diff is less than 0, then we need to remove some rows
            // at exactly 0, we don't need to do anything
            if (diff > 0) {
                for (RowModel rowModel : newViewModel.subList(
                    viewModel.size(),
                    newViewModel.size()
                )) {
                    createVariantPanel(rowModel);
                }
            } else if (diff < 0) {
                int newModelSize = newViewModel.size();
                int absDiff = Math.abs(diff); // -1 becomes 1

                for (int i = 0; i < absDiff; i++) {
                    // newModelSize is the index from which we want to remove everything
                    // We want the panels array to be the same size as  newModelSize
                    VariantPanel panelToDelete = panels.get(
                        newModelSize + absDiff - 1
                    );
                    containerPanel.remove(panelToDelete);
                    buttonGroup.remove(panelToDelete.getRadioButton());
                    panels.remove(panelToDelete);
                }
            }
        } else {
            // first time
            for (RowModel rowModel : newViewModel) {
                createVariantPanel(rowModel);
            }
        }

        viewModel = newViewModel;

        revalidate();
        repaint();
    }

    // Create panel, add it to lists and attach events
    public VariantPanel createVariantPanel(RowModel rowModel) {
        VariantPanel vPanel = new VariantPanel(rowModel);
        vPanel.addSelectListener(e -> {
            for (Consumer<RowModel> listener : selectListeners) {
                listener.accept(e);
            }
        });
        vPanel.addChangeListener(e -> {
            for (Consumer<RowModel> listener : changeListeners) {
                listener.accept(e);
            }
        });
        vPanel.addDeleteListener(e -> {
            for (Consumer<RowModel> listener : deleteListeners) {
                listener.accept(e);
            }
        });
        containerPanel.add(vPanel);
        buttonGroup.add(vPanel.getRadioButton());
        panels.add(vPanel);
        return vPanel;
    }

    // Events that parent can listen to
    public void addCreateListener(Consumer<String> listener) {
        if (listener != null) {
            this.createListeners.add(listener);
        }
    }

    public void addSelectListener(Consumer<RowModel> listener) {
        if (listener != null) {
            this.selectListeners.add(listener);
        }
    }

    public void addChangeListener(Consumer<RowModel> listener) {
        if (listener != null) {
            this.changeListeners.add(listener);
        }
    }

    public void addDeleteListener(Consumer<RowModel> listener) {
        if (listener != null) {
            this.deleteListeners.add(listener);
        }
    }
}
