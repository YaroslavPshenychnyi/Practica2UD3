package src.gui.forms;

import com.github.lgooddatepicker.components.DatePicker;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class ClientForm {
    private JPanel mainPanel;
    private JTextField nombre;
    private JTextField email;
    private JButton createButton;
    private JButton deleteButton;
    private JTable table;
    private JCheckBox activo;
    private JComboBox tipo;

    public ClientForm() {
        table.setModel(new DefaultTableModel(
                new Object[]{"ID", "Nombre", "Email", "Tipo", "Activo"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column != 0;
            }


        });

        table.setPreferredScrollableViewportSize(new Dimension(600, 200));
        table.setMinimumSize(new Dimension(600, 200));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    }

    public JPanel getMainPanel() {
        return mainPanel;
    }

    public JTextField getNombre() {
        return nombre;
    }

    public JTextField getEmail() {
        return email;
    }

    public JButton getCreateButton() {
        return createButton;
    }

    public JButton getDeleteButton() {
        return deleteButton;
    }

    public JTable getTable() {
        return table;
    }

    public JCheckBox getActivo() {
        return activo;
    }

    public JComboBox getTipo() {
        return tipo;
    }
}
