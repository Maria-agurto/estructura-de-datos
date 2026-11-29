package grupo1.ui.swing;

import grupo1.estructuras.arbol.ArbolRojoNegro;
import grupo1.estructuras.grafo.Grafo;
import grupo1.modelo.Accion;
import grupo1.modelo.ItemPedido;
import grupo1.modelo.MapaCiudad;
import grupo1.modelo.Pedido;
import grupo1.modelo.Producto;
import grupo1.modelo.TipoEnvio;
import grupo1.servicio.ServicioPedidos;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.text.ParseException;
import java.util.ArrayList;

/**
 * Panel del Vendedor: registro de pedidos (con carrito temporal), cola de pedidos y deshacer.
 * Toda la logica vive en ServicioPedidos; aqui solo hay interfaz. Las estructuras se reciben
 * por el constructor (son las instancias compartidas de la aplicacion).
 */
public class PanelPedidos extends JPanel {

    private final ServicioPedidos servicioPedidos;
    private final ArbolRojoNegro arbol;
    private final Grafo grafo;
    private final String usernameVendedor;

    // carrito temporal (aun no es un pedido)
    private final ArrayList<ItemPedido> carrito = new ArrayList<>();

    // formulario
    private final JTextField txtCliente = new JTextField(20);
    private final JComboBox<OpcionDestino> cmbDestino = new JComboBox<>();
    private final JComboBox<TipoEnvio> cmbTipoEnvio = new JComboBox<>(TipoEnvio.values());
    private final JComboBox<OpcionProducto> cmbProducto = new JComboBox<>();
    private final JSpinner spnCantidad = new JSpinner(new SpinnerNumberModel(1, 1, 10000, 1));
    private final JButton btnAgregar = new JButton("Agregar ítem");

    // carrito
    private final DefaultTableModel modeloCarrito = new DefaultTableModel(
            new Object[]{"ID", "Producto", "Cantidad", "Subtotal"}, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };
    private final JTable tablaCarrito = new JTable(modeloCarrito);
    private final JButton btnQuitar = new JButton("Quitar ítem");
    private final JLabel lblTotal = new JLabel("Total: S/ 0.00");
    private final JButton btnRegistrar = new JButton("Registrar Pedido");

    // cola de pedidos
    private final DefaultTableModel modeloPedidos = new DefaultTableModel(
            new Object[]{"Código", "Cliente", "Destino", "Tipo Envío", "Puntaje", "Estado"}, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };
    private final JTable tablaPedidos = new JTable(modeloPedidos);
    private final JCheckBox chkSoloEnCola = new JCheckBox("Mostrar solo pedidos en cola", true);
    private final JButton btnDeshacer = new JButton("Deshacer Último Pedido");
    private final JLabel lblResumen = new JLabel(" ");

    public PanelPedidos(ServicioPedidos servicioPedidos, ArbolRojoNegro arbol, Grafo grafo,
                        String usernameVendedor) {
        if (servicioPedidos == null || arbol == null || grafo == null) {
            throw new IllegalArgumentException("Las estructuras y servicios compartidos no pueden ser nulos");
        }
        if (usernameVendedor == null || usernameVendedor.trim().isEmpty()) {
            throw new IllegalArgumentException("Debe indicarse el vendedor autenticado");
        }
        this.servicioPedidos = servicioPedidos;
        this.arbol = arbol;
        this.grafo = grafo;
        this.usernameVendedor = usernameVendedor.trim();

        construirInterfaz();
        conectarEventos();
        refrescarDatos();
    }

    // ------------------------------------------------------------------
    // Construccion de la interfaz
    // ------------------------------------------------------------------

    private void construirInterfaz() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JSplitPane division = new JSplitPane(JSplitPane.VERTICAL_SPLIT, construirSeccionRegistro(),
                construirSeccionCola());
        division.setResizeWeight(0.5);
        division.setBorder(null);
        add(division, BorderLayout.CENTER);
    }

    private JPanel construirSeccionRegistro() {
        JPanel seccion = new JPanel(new BorderLayout(10, 0));
        seccion.setBorder(BorderFactory.createTitledBorder("Registro de pedido"));

        // ---- formulario (izquierda)
        JPanel formulario = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        agregarFila(formulario, gbc, 0, "Cliente:", txtCliente);
        agregarFila(formulario, gbc, 1, "Destino:", cmbDestino);
        agregarFila(formulario, gbc, 2, "Tipo de envío:", cmbTipoEnvio);
        agregarFila(formulario, gbc, 3, "Producto:", cmbProducto);
        agregarFila(formulario, gbc, 4, "Cantidad:", spnCantidad);

        gbc.gridx = 1;
        gbc.gridy = 5;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.EAST;
        formulario.add(btnAgregar, gbc);

        // ---- carrito (centro)
        tablaCarrito.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaCarrito.setFillsViewportHeight(true);
        tablaCarrito.getTableHeader().setReorderingAllowed(false);
        tablaCarrito.getColumnModel().getColumn(0).setPreferredWidth(80);
        tablaCarrito.getColumnModel().getColumn(1).setPreferredWidth(220);
        alinearDerecha(tablaCarrito, 2);
        alinearDerecha(tablaCarrito, 3);

        JPanel pieCarrito = new JPanel(new BorderLayout());
        JPanel izquierdaPie = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
        izquierdaPie.add(btnQuitar);
        JPanel derechaPie = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        derechaPie.add(lblTotal);
        derechaPie.add(btnRegistrar);
        pieCarrito.add(izquierdaPie, BorderLayout.WEST);
        pieCarrito.add(derechaPie, BorderLayout.EAST);

        JPanel carritoPanel = new JPanel(new BorderLayout(0, 4));
        carritoPanel.add(new JLabel("Carrito del pedido"), BorderLayout.NORTH);
        carritoPanel.add(new JScrollPane(tablaCarrito), BorderLayout.CENTER);
        carritoPanel.add(pieCarrito, BorderLayout.SOUTH);

        seccion.add(formulario, BorderLayout.WEST);
        seccion.add(carritoPanel, BorderLayout.CENTER);
        seccion.setPreferredSize(new Dimension(900, 300));
        return seccion;
    }

    private JPanel construirSeccionCola() {
        JPanel seccion = new JPanel(new BorderLayout(0, 6));
        seccion.setBorder(BorderFactory.createTitledBorder("Pedidos en cola"));

        tablaPedidos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaPedidos.setFillsViewportHeight(true);
        tablaPedidos.getTableHeader().setReorderingAllowed(false);
        tablaPedidos.getColumnModel().getColumn(0).setPreferredWidth(90);
        tablaPedidos.getColumnModel().getColumn(1).setPreferredWidth(200);
        tablaPedidos.getColumnModel().getColumn(2).setPreferredWidth(170);
        alinearCentro(tablaPedidos, 4);

        JPanel barra = new JPanel(new BorderLayout());
        JPanel izquierda = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        izquierda.add(chkSoloEnCola);
        izquierda.add(lblResumen);
        JPanel derecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        derecha.add(btnDeshacer);
        barra.add(izquierda, BorderLayout.WEST);
        barra.add(derecha, BorderLayout.EAST);

        seccion.add(barra, BorderLayout.NORTH);
        seccion.add(new JScrollPane(tablaPedidos), BorderLayout.CENTER);
        return seccion;
    }

    private void agregarFila(JPanel panel, GridBagConstraints gbc, int fila, String etiqueta,
                             java.awt.Component campo) {
        gbc.gridy = fila;
        gbc.gridx = 0;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.WEST;
        panel.add(new JLabel(etiqueta), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(campo, gbc);
    }

    private void alinearDerecha(JTable tabla, int columna) {
        DefaultTableCellRenderer r = new DefaultTableCellRenderer();
        r.setHorizontalAlignment(SwingConstants.RIGHT);
        tabla.getColumnModel().getColumn(columna).setCellRenderer(r);
    }

    private void alinearCentro(JTable tabla, int columna) {
        DefaultTableCellRenderer r = new DefaultTableCellRenderer();
        r.setHorizontalAlignment(SwingConstants.CENTER);
        tabla.getColumnModel().getColumn(columna).setCellRenderer(r);
    }

    // ------------------------------------------------------------------
    // Eventos
    // ------------------------------------------------------------------

    private void conectarEventos() {
        btnAgregar.addActionListener(e -> agregarItem());
        btnQuitar.addActionListener(e -> quitarItem());
        btnRegistrar.addActionListener(e -> registrarPedido());
        btnDeshacer.addActionListener(e -> deshacerUltimoPedido());
        chkSoloEnCola.addActionListener(e -> refrescarTablaPedidos());
    }

    private void agregarItem() {
        OpcionProducto opcion = (OpcionProducto) cmbProducto.getSelectedItem();
        if (opcion == null) {
            mostrarAdvertencia("No hay productos disponibles para agregar.");
            return;
        }
        int cantidad;
        try {
            spnCantidad.commitEdit();
            cantidad = ((Number) spnCantidad.getValue()).intValue();
        } catch (ParseException ex) {
            mostrarAdvertencia("La cantidad no es válida.");
            return;
        }
        if (cantidad <= 0) {
            mostrarAdvertencia("La cantidad debe ser mayor que 0.");
            return;
        }

        Producto producto = opcion.producto;
        ItemPedido existente = buscarEnCarrito(producto.getId());
        int yaEnCarrito = existente == null ? 0 : existente.getCantidad();
        if (yaEnCarrito + cantidad > producto.getStock()) {
            mostrarAdvertencia("Stock insuficiente para \"" + producto.getNombre() + "\": disponible "
                    + producto.getStock() + ", en el carrito " + yaEnCarrito + ", solicitado " + cantidad + ".");
            return;
        }

        if (existente != null) {
            existente.setCantidad(yaEnCarrito + cantidad);   // mismo producto: se suma la cantidad
        } else {
            carrito.add(new ItemPedido(producto.getId(), cantidad));
        }
        spnCantidad.setValue(1);
        refrescarCarrito();
    }

    private void quitarItem() {
        int fila = tablaCarrito.getSelectedRow();
        if (fila < 0) {
            mostrarAdvertencia("Seleccione el ítem del carrito que desea quitar.");
            return;
        }
        carrito.remove(fila);
        refrescarCarrito();
    }

    private void registrarPedido() {
        OpcionDestino destino = (OpcionDestino) cmbDestino.getSelectedItem();
        TipoEnvio tipo = (TipoEnvio) cmbTipoEnvio.getSelectedItem();
        String cliente = txtCliente.getText().trim();

        if (cliente.isEmpty()) {
            mostrarAdvertencia("Ingrese el nombre del cliente.");
            txtCliente.requestFocusInWindow();
            return;
        }
        if (destino == null) {
            mostrarAdvertencia("No hay destinos disponibles en el mapa.");
            return;
        }
        if (carrito.isEmpty()) {
            mostrarAdvertencia("El carrito está vacío. Agregue al menos un producto.");
            return;
        }

        try {
            // se envia una copia: el servicio consolida y valida stock contra el arbol compartido
            ArrayList<ItemPedido> copia = new ArrayList<>();
            for (ItemPedido item : carrito) {
                copia.add(new ItemPedido(item.getIdProducto(), item.getCantidad()));
            }
            Pedido pedido = servicioPedidos.registrarPedido(cliente, destino.id, tipo, copia, usernameVendedor);

            JOptionPane.showMessageDialog(this,
                    "Pedido " + pedido.getCodigo() + " registrado.\nPuntaje de prioridad: " + pedido.getPuntaje(),
                    "Pedido registrado", JOptionPane.INFORMATION_MESSAGE);
            limpiarFormulario();
        } catch (IllegalArgumentException ex) {
            // stock insuficiente, cliente invalido, destino invalido...
            mostrarAdvertencia(ex.getMessage());
        } catch (IllegalStateException ex) {
            mostrarError(ex.getMessage());
        } finally {
            refrescarDatos();   // el stock pudo cambiar
        }
    }

    private void deshacerUltimoPedido() {
        if (!servicioPedidos.hayAccionesParaDeshacer()) {
            JOptionPane.showMessageDialog(this, "No hay acciones para deshacer.", "Deshacer",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Accion ultima = servicioPedidos.verUltimaAccion();
        String codigo = ultima == null ? "" : ultima.getCodigoPedido();
        int respuesta = JOptionPane.showConfirmDialog(this,
                "¿Anular el pedido " + codigo + " y devolver su stock al inventario?",
                "Deshacer último pedido", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            Pedido anulado = servicioPedidos.deshacerUltimaAccion();
            JOptionPane.showMessageDialog(this,
                    "Pedido " + anulado.getCodigo() + " anulado. El stock fue repuesto.",
                    "Deshacer", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalStateException | IllegalArgumentException ex) {
            // RN-07: el pedido ya no esta EN_COLA (u otro problema de estado)
            JOptionPane.showMessageDialog(this, ex.getMessage(), "No se puede deshacer",
                    JOptionPane.WARNING_MESSAGE);
        } finally {
            refrescarDatos();
        }
    }

    // ------------------------------------------------------------------
    // Refresco de datos
    // ------------------------------------------------------------------

    /** Actualiza combos de productos/destinos, carrito y tabla de pedidos. Llamar al abrir el panel. */
    public void refrescarDatos() {
        refrescarDestinos();
        refrescarProductos();
        refrescarCarrito();
        refrescarTablaPedidos();
    }

    private void refrescarDestinos() {
        OpcionDestino seleccionado = (OpcionDestino) cmbDestino.getSelectedItem();
        cmbDestino.removeAllItems();
        OpcionDestino aSeleccionar = null;
        for (int id = 0; id < grafo.getCantidadNodos(); id++) {
            if (id == MapaCiudad.ALMACEN) {
                continue;   // el almacen es el origen, no un destino
            }
            OpcionDestino opcion = new OpcionDestino(id, grafo.getNombre(id));
            cmbDestino.addItem(opcion);
            if (seleccionado != null && seleccionado.id == id) {
                aSeleccionar = opcion;
            }
        }
        if (aSeleccionar != null) {
            cmbDestino.setSelectedItem(aSeleccionar);
        }
    }

    private void refrescarProductos() {
        OpcionProducto seleccionado = (OpcionProducto) cmbProducto.getSelectedItem();
        cmbProducto.removeAllItems();
        OpcionProducto aSeleccionar = null;
        for (Producto p : arbol.inorden()) {
            if (p.getStock() <= 0) {
                continue;   // solo productos disponibles
            }
            OpcionProducto opcion = new OpcionProducto(p);
            cmbProducto.addItem(opcion);
            if (seleccionado != null && seleccionado.producto.getId() == p.getId()) {
                aSeleccionar = opcion;
            }
        }
        if (aSeleccionar != null) {
            cmbProducto.setSelectedItem(aSeleccionar);
        }
    }

    private void refrescarCarrito() {
        modeloCarrito.setRowCount(0);
        double total = 0;
        for (ItemPedido item : carrito) {
            Producto p = arbol.buscar(item.getIdProducto());
            String nombre = p == null ? "(producto no encontrado)" : p.getNombre();
            double subtotal = p == null ? 0 : p.getPrecio() * item.getCantidad();
            total += subtotal;
            modeloCarrito.addRow(new Object[]{item.getIdProducto(), nombre, item.getCantidad(),
                    String.format("S/ %.2f", subtotal)});
        }
        lblTotal.setText(String.format("Total: S/ %.2f", total));
    }

    private void refrescarTablaPedidos() {
        modeloPedidos.setRowCount(0);
        ArrayList<Pedido> lista = chkSoloEnCola.isSelected()
                ? servicioPedidos.listarPendientes()
                : servicioPedidos.listarHistorial();
        for (Pedido p : lista) {
            modeloPedidos.addRow(new Object[]{
                    p.getCodigo(),
                    p.getCliente(),
                    nombreDestino(p.getIdNodoDestino()),
                    p.getTipoEnvio(),
                    p.getPuntaje(),
                    p.getEstado()
            });
        }
        lblResumen.setText("En cola: " + servicioPedidos.getCantidadEnCola()
                + "  |  Mostrando: " + lista.size());
    }

    private String nombreDestino(int idNodo) {
        if (grafo.existeNodo(idNodo)) {
            return idNodo + " - " + grafo.getNombre(idNodo);
        }
        return idNodo + " - (desconocido)";
    }

    // ------------------------------------------------------------------
    // Auxiliares
    // ------------------------------------------------------------------

    private ItemPedido buscarEnCarrito(int idProducto) {
        for (ItemPedido item : carrito) {
            if (item.getIdProducto() == idProducto) {
                return item;
            }
        }
        return null;
    }

    private void limpiarFormulario() {
        txtCliente.setText("");
        carrito.clear();
        spnCantidad.setValue(1);
        cmbTipoEnvio.setSelectedIndex(0);
    }

    private void mostrarAdvertencia(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Atención", JOptionPane.WARNING_MESSAGE);
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }

    // ---------- elementos de los combos ----------

    private static class OpcionDestino {
        final int id;
        final String nombre;

        OpcionDestino(int id, String nombre) {
            this.id = id;
            this.nombre = nombre;
        }

        @Override
        public String toString() {
            return id + " - " + nombre;
        }
    }

    private static class OpcionProducto {
        final Producto producto;

        OpcionProducto(Producto producto) {
            this.producto = producto;
        }

        @Override
        public String toString() {
            return producto.getId() + " - " + producto.getNombre()
                    + " (stock: " + producto.getStock() + ")";
        }
    }
}
