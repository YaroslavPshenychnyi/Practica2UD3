package src.gui.controllers;

import src.gui.Application;
import src.gui.Controller;
import src.gui.WrappedModel;
import src.gui.WrappedView;
import src.gui.forms.ProductoForm;

import javax.swing.event.TableModelEvent;
import javax.swing.event.TableModelListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableModel;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;

public class ProductoController
        extends Controller<WrappedModel<Application>, WrappedView<ProductoForm>> {

    public ProductoController(MainController parent, WrappedModel<Application> model) {
        super(parent, model, new WrappedView<>(new ProductoForm()));
        loadTable();
    }

    public void loadTable() {
        DefaultTableModel tableModel =
                (DefaultTableModel) getView().get().getTable().getModel();
        tableModel.setRowCount(0);

        if(getModel().get() == null) return;
        try {
            ArrayList<DevOpsTool> tools = getModel().get().getAllDevOpsTools();
            if (tools != null) {
                for (DevOpsTool d : tools) {
                    Object[] row = new Object[]{
                            d.getId(),
                            d.getProductName(),
                            d.getDeveloper(),
                            d.getLaunchDate(),
                            d.getLicence(),
                            d.getSizeMB(),
                            d.getDescription(),
                            d.getCategoria(),
                            d.isCloudBased(),
                            d.getProveedorId()
                    };
                    tableModel.addRow(row);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void initController() {
        getView().get().getCreateButton().addActionListener(e -> {
            if(getModel().get() == null) return;
            DevOpsTool d = new DevOpsTool(
                    getView().get().getNameField().getText(),
                    getView().get().getDeveloperField().getText(),
                    getView().get().getDatePicker().getDate(),
                    getView().get().getLicenceField().getText(),
                    Double.parseDouble(getView().get().getSizeField().getText()),
                    getView().get().getDescField().getText(),
                    getView().get().getCategoryBox().getSelectedItem().toString(),
                    getView().get().getCloudBasedBox().isSelected(),
                    (int) getView().get().getProveedorID().getValue()
            );

            try {
                getModel().get().addDevOpsTool(d);
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            loadTable();
        });

        getView().get().getDeleteButton().addActionListener(e -> {
            if(getModel().get() == null) return;
            int row = getView().get().getTable().getSelectedRow();
            if (row >= 0) {
                int id = (int) getView().get().getTable().getValueAt(row, 0);
                try {
                    getModel().get().deleteDevOpsTool(id);
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
                loadTable();
            }
        });

        TableModel model = getView().get().getTable().getModel();
        model.addTableModelListener(new TableModelListener() {
            @Override
            public void tableChanged(TableModelEvent e) {
                if (getModel().get() == null) return;
                if (e.getType() != TableModelEvent.UPDATE) return;

                int row = e.getFirstRow();
                int column = e.getColumn();

                if (row < 0 || column < 0) return;

                int id = (int) model.getValueAt(row, 0);
                try {
                    DevOpsTool tool = getModel().get().getDevOpsToolById(id);

                    Object value = model.getValueAt(row, column);
                    switch (column) {
                        case 1:
                            tool.setProductName((String) value);
                            break;
                        case 2:
                            tool.setDeveloper((String) value);
                            break;
                        case 3:
                            tool.setLaunchDate(LocalDate.parse(value.toString()));
                            break;
                        case 4:
                            tool.setLicence((String) value);
                            break;
                        case 5:
                            tool.setSizeMB(Double.parseDouble(value.toString()));
                            break;
                        case 6:
                            tool.setDescription((String) value);
                            break;
                        case 7:
                            tool.setCategoria((String) value);
                            break;
                        case 8:
                            tool.setCloudBased(Boolean.parseBoolean(value.toString()));
                            break;
                        case 9:
                            tool.setProveedorId(Integer.parseInt(value.toString()));
                            break;
                    }

                    getModel().get().updateDevOpsTool(tool);
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        });
    }
}
