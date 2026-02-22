package src.gui.controllers;

import org.hibernate.Session;
import src.app.Cliente;
import src.app.LineaPedido;
import src.app.Pedido;
import src.app.Producto;
import src.gui.Application;
import src.gui.Controller;
import src.gui.PedidoView;
import src.gui.WrappedModel;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public class PedidoController
        extends Controller<WrappedModel<Application>, PedidoView> {

    public PedidoController(Controller<?, ?> parent,
                            WrappedModel<Application> model) {

        super(parent, model, new PedidoView());

        initController();

        if (!Application.getInstance().isConnected()) {
            return;
        }

        loadInitialData();
    }

    public void loadInitialData() {
        loadClientes();
        loadProductos();
        loadPedidos();
    }

    private void loadClientes() {
        List<Cliente> clientes = Application.getInstance()
                .executeInTransaction((Function<Session, List<Cliente>>) session ->
                        session.createQuery("from Cliente", Cliente.class).list()
                );
        getView().setClientes(clientes);
    }

    private void loadProductos() {
        List<Producto> productos = Application.getInstance()
                .executeInTransaction((Function<Session, List<Producto>>) session ->
                        session.createQuery("from Producto", Producto.class).list()
                );
        getView().setProductos(productos);
    }

    public void loadPedidos() {

        List<Pedido> pedidos =
                Application.getInstance().executeInTransaction((Function<Session, List<Pedido>>) session ->
                        session.createQuery(
                                "select distinct p from Pedido p " +
                                        "left join fetch p.lineas " +
                                        "left join fetch p.cliente",
                                Pedido.class
                        ).list()
                );

        getView().setPedidos(pedidos);
    }

    private void initController() {

        final PedidoView view = getView();

        view.getCreateButton().addActionListener(e -> createPedido());

        view.getUpdateButton().addActionListener(e -> updatePedido());

        view.getDeleteButton().addActionListener(e -> deletePedido());

        view.getAddLineButton().addActionListener(e -> {
            if (!Application.getInstance().isConnected()) {
                JOptionPane.showMessageDialog(getView().getMainPanel(),
                        "Connect to database first",
                        "Warning",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            ((PedidoView.LineaTableModel) view.getLineasTable().getModel())
                    .addLine(null, 1, null);
        });

        view.getRemoveLineButton().addActionListener(e -> {
            if(!Application.getInstance().isConnected()) {
                JOptionPane.showMessageDialog(getView().getMainPanel(),
                        "Connect to database first",
                        "Warning",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            int row = view.getLineasTable().getSelectedRow();
            if (row >= 0) {
                ((PedidoView.LineaTableModel) view.getLineasTable().getModel())
                        .removeLine(row);
            }
        });

        view.getPedidoList().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {

                Pedido selected = view.getPedidoList().getSelectedValue();
                if (selected == null) {
                    clearForm();
                    return;
                }

                Pedido loaded = Application.getInstance()
                        .executeInTransaction((Function<Session, Pedido>) session ->
                                session.createQuery(
                                                "select distinct p from Pedido p " +
                                                        "left join fetch p.lineas l " +
                                                        "left join fetch l.producto " +
                                                        "left join fetch p.cliente " +
                                                        "where p.id = :id",
                                                Pedido.class
                                        )
                                        .setParameter("id", selected.getId())
                                        .uniqueResult()
                        );

                if (loaded != null) {
                    fillForm(loaded);
                }
            }
        });
    }

    private void createPedido() {
        if (!Application.getInstance().isConnected()) {
            JOptionPane.showMessageDialog(getView().getMainPanel(),
                    "Connect to database first",
                    "Warning",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        final PedidoView view = getView();

        if (view.getClienteBox().getSelectedItem() == null) {
            JOptionPane.showMessageDialog(view.getMainPanel(),
                    "Seleccione un cliente", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Pedido pedido = new Pedido();
        pedido.setFecha(view.getFechaPicker().getDate());
        pedido.setCliente((Cliente) view.getClienteBox().getSelectedItem());

        List<LineaPedido> lineas = extractLineasFromTable(pedido);
        pedido.setLineas(lineas);

        Application.getInstance().executeInTransaction(session -> {
            session.persist(pedido);
            return null;
        });

        loadPedidos();
        clearForm();
    }

    private void updatePedido() {
        if (!Application.getInstance().isConnected()) {
            JOptionPane.showMessageDialog(getView().getMainPanel(),
                    "Connect to database first",
                    "Warning",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        final PedidoView view = getView();
        final Pedido selected = view.getPedidoList().getSelectedValue();
        if (selected == null) {
            JOptionPane.showMessageDialog(view.getMainPanel(),
                    "Seleccione un pedido para actualizar", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Application.getInstance().executeInTransaction(session -> {
            Pedido managed = session.get(Pedido.class, selected.getId());
            if (managed == null) return null;

            managed.setFecha(view.getFechaPicker().getDate());
            managed.setCliente((Cliente) view.getClienteBox().getSelectedItem());

            managed.getLineas().clear();

            List<LineaPedido> nuevas = extractLineasFromTable(managed);
            for (LineaPedido lp : nuevas) {
                lp.setPedido(managed);
                managed.getLineas().add(lp);
            }

            session.merge(managed);
            return null;
        });

        loadPedidos();
    }

    private void deletePedido() {
        if (!Application.getInstance().isConnected()) {
            JOptionPane.showMessageDialog(getView().getMainPanel(),
                    "Connect to database first",
                    "Warning",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        final PedidoView view = getView();
        final Pedido selected = view.getPedidoList().getSelectedValue();
        if (selected == null) {
            JOptionPane.showMessageDialog(view.getMainPanel(),
                    "Seleccione un pedido para eliminar", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(view.getMainPanel(),
                "¿Eliminar pedido seleccionado?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        Application.getInstance().executeInTransaction(session -> {
            Pedido managed = session.get(Pedido.class, selected.getId());
            if (managed != null) session.remove(managed);
            return null;
        });

        loadPedidos();
        clearForm();
    }


    private void loadPedidoToForm(Pedido pedido) {
        if (pedido == null) {
            clearForm();
            return;
        }

        Pedido fullyLoaded = Application.getInstance()
                .executeInTransaction((Function<Session, Pedido>) session -> {
                    Pedido p = session.createQuery(
                                    "select distinct p from Pedido p "
                                            + "left join fetch p.lineas l "
                                            + "left join fetch l.producto "
                                            + "where p.id = :id", Pedido.class)
                            .setParameter("id", pedido.getId())
                            .uniqueResult();
                    if (p == null) p = session.get(Pedido.class, pedido.getId());
                    return p;
                });

        fillForm(fullyLoaded);
    }

    private List<LineaPedido> extractLineasFromTable(Pedido pedido) {

        PedidoView.LineaTableModel model =
                (PedidoView.LineaTableModel) getView().getLineasTable().getModel();

        List<LineaPedido> result = new java.util.ArrayList<>();

        for (int i = 0; i < model.getRowCount(); i++) {

            Object prodObj = model.getValueAt(i, 0);
            Producto producto = prodObj instanceof Producto ? (Producto) prodObj : null;
            Integer cantidad = null;
            Object cantObj = model.getValueAt(i, 1);
            if (cantObj instanceof Integer) cantidad = (Integer) cantObj;
            else {
                try {
                    cantidad = Integer.parseInt(String.valueOf(cantObj));
                } catch (Exception ignored) {
                    cantidad = 1;
                }
            }

            java.math.BigDecimal precio = null;
            Object precioObj = model.getValueAt(i, 2);
            if (precioObj instanceof java.math.BigDecimal) precio = (java.math.BigDecimal) precioObj;
            else {
                try {
                    precio = new java.math.BigDecimal(String.valueOf(precioObj));
                } catch (Exception ignored) {
                    precio = java.math.BigDecimal.ZERO;
                }
            }

            if (producto == null) continue;

            LineaPedido lp = new LineaPedido();
            lp.setPedido(pedido);
            lp.setProducto(producto);
            lp.setCantidad(cantidad);
            lp.setPrecio(precio);

            result.add(lp);
        }

        return result;
    }

    public void clearForm() {

        PedidoView view = getView();

        view.getFechaPicker().clear();
        view.getClienteBox().setSelectedIndex(-1);

        ((PedidoView.LineaTableModel) view.getLineasTable().getModel()).clear();
    }

    private void fillForm(Pedido pedido) {

        PedidoView view = getView();

        view.getFechaPicker().setDate(pedido.getFecha());

        Cliente clientePedido = pedido.getCliente();

        JComboBox<Cliente> box = view.getClienteBox();

        for (int i = 0; i < box.getItemCount(); i++) {
            Cliente c = box.getItemAt(i);
            if (c.getId().equals(clientePedido.getId())) {
                box.setSelectedIndex(i);
                break;
            }
        }

        ((PedidoView.LineaTableModel)
                view.getLineasTable().getModel())
                .setLines(new java.util.ArrayList<>(pedido.getLineas()));
    }

    public void clearAll() {
        clearForm();
        getView().getClienteBox().removeAllItems();
        getView().lineaTableModel.clear();
        ((DefaultListModel<Pedido>)getView().getPedidoList().getModel()).clear();
    }
}
