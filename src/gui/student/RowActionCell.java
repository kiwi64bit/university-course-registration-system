package gui.student;

import javax.swing.*;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.util.function.IntConsumer;

class RowActionCell extends AbstractCellEditor implements TableCellRenderer, TableCellEditor {

    private final JPanel rendererPanel = new JPanel(new GridBagLayout());
    private final JButton rendererButton = new JButton();

    private final JPanel editorPanel = new JPanel(new GridBagLayout());
    private final JButton editorButton = new JButton();

    private final int actionColumn;
    private final IntConsumer onAction;
    private int currentModelRow = -1;

    RowActionCell(int actionColumn, IntConsumer onAction) {
        this.actionColumn = actionColumn;
        this.onAction = onAction;

        configureButton(rendererButton);
        configureButton(editorButton);

        rendererPanel.setOpaque(true);
        rendererPanel.add(rendererButton);

        editorPanel.setOpaque(true);
        editorPanel.add(editorButton);

        editorButton.addActionListener(_ -> {
            int row = currentModelRow;
            fireEditingStopped();
            if (row >= 0 && onAction != null) {
                onAction.accept(row);
            }
        });
    }

    private void configureButton(JButton button) {
        button.setUI(new BasicButtonUI());
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setMargin(new Insets(4, 10, 4, 10));
    }

    private void applyStyle(JPanel panel, JButton button, Object value, Color rowBg) {
        panel.setBackground(rowBg);
        String label = value == null ? "" : value.toString().trim();
        if (label.isEmpty()) {
            button.setVisible(false);
            button.setText("");
            return;
        }

        button.setVisible(true);
        button.setText(label);
        button.setForeground(Color.WHITE);
        if ("Withdraw".equalsIgnoreCase(label)) {
            button.setBackground(new Color(220, 38, 38));
        } else {
            button.setBackground(new Color(8, 45, 115));
        }
    }

    @Override
    public Component getTableCellRendererComponent(
            JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column
    ) {
        Color rowBg = isSelected ? table.getSelectionBackground() : Color.WHITE;
        applyStyle(rendererPanel, rendererButton, value, rowBg);
        return rendererPanel;
    }

    @Override
    public Component getTableCellEditorComponent(
            JTable table, Object value, boolean isSelected, int row, int column
    ) {
        currentModelRow = table.convertRowIndexToModel(row);
        applyStyle(editorPanel, editorButton, value, table.getSelectionBackground());
        return editorPanel;
    }

    @Override
    public Object getCellEditorValue() {
        return editorButton.getText();
    }

    void installOn(JTable table) {
        var column = table.getColumnModel().getColumn(actionColumn);
        column.setCellRenderer(this);
        column.setCellEditor(this);
        column.setMinWidth(110);
        column.setPreferredWidth(120);
        column.setMaxWidth(140);
    }
}