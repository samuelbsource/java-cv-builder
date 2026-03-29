package uk.ac.kingston.ku2450100.view;

import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import uk.ac.kingston.ku2450100.model.RowModel;

public class VariantPanel extends JPanel {

    private RowModel viewModel;
    private JRadioButton radioButton;
    private JButton changeButton;
    private JButton deleteButton;
    private List<Consumer<RowModel>> selectListeners;
    private List<Consumer<RowModel>> changeListeners;
    private List<Consumer<RowModel>> deleteListeners;

    public VariantPanel(RowModel viewModel) {
        setLayout(new FlowLayout(FlowLayout.CENTER, 15, 0));

        selectListeners = new ArrayList<>();
        deleteListeners = new ArrayList<>();
        changeListeners = new ArrayList<>();

        radioButton = new JRadioButton(viewModel.getVariant());
        changeButton = new JButton("Change");
        deleteButton = new JButton("Delete");

        add(radioButton);
        add(changeButton);
        add(deleteButton);

        this.radioButton.addActionListener(e -> {
            for (Consumer<RowModel> listener : selectListeners) {
                listener.accept(this.viewModel);
            }
        });

        this.changeButton.addActionListener(e -> {
            for (Consumer<RowModel> listener : changeListeners) {
                listener.accept(this.viewModel);
            }
        });

        this.deleteButton.addActionListener(e -> {
            for (Consumer<RowModel> listener : deleteListeners) {
                listener.accept(this.viewModel);
            }
        });

        setViewModel(viewModel);
    }

    public void setViewModel(RowModel viewModel) {
        this.viewModel = viewModel;
        syncWithModel();
    }

    public JRadioButton getRadioButton() {
        return radioButton;
    }

    // Called to update text
    private void syncWithModel() {
        radioButton.setText(viewModel.getVariant());

        // If model changes (in some other way than clicking on the button)
        if (radioButton.isSelected() != viewModel.getIsSelected()) {
            radioButton.setSelected(viewModel.getIsSelected());
        }

        revalidate();
        repaint();
    }

    // Events that parent can listen to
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
