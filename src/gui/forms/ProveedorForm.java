package src.gui.forms;

import com.github.lgooddatepicker.components.DatePicker;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class ProveedorForm {
    private JPanel mainPanel;
    private JTextField nombre;
    private JTextField email;
    private JButton createButton;
    private JButton deleteButton;
    private JList proveedorList;
    private JButton deleteProductoButton;
    private JList productosList;


    public ProveedorForm() {
        proveedorList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        productosList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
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

    public JList getProveedorList() {
        return proveedorList;
    }

    public JButton getDeleteProductoButton() {
        return deleteProductoButton;
    }

    public JList getProductosList() {
        return productosList;
    }
}

