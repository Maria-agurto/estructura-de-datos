package grupo1.ui.swing;

import grupo1.estructuras.arbol.ArbolRojoNegro;
import grupo1.modelo.Producto;
import grupo1.estructuras.ordenamiento.QuickSort;
import java.util.ArrayList;
import java.util.Objects;
import java.util.function.IntPredicate;
import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;

public class PanelInventario extends JPanel {
    private final ArbolRojoNegro arbol;
    private final boolean esAdministrador;
    private final IntPredicate tienePedidoActivo;
    private JTable tabla;
    private DefaultTableModel modeloTabla;
    private JTextField txtBuscar;
    private JComboBox<String> cmbOrden;
    private JLabel lblResultado, lblTotal, lblDisponibles, lblAgotados, lblUnidades;
    private JButton btnEditar, btnReponer, btnDescontar, btnEliminar;
    private Integer idBuscado = null;

    public PanelInventario(ArbolRojoNegro arbol, boolean esAdministrador, IntPredicate tienePedidoActivo) {
        this.arbol = arbol;
        this.esAdministrador = esAdministrador;
        this.tienePedidoActivo = Objects.requireNonNull(tienePedidoActivo);
        iniciarComponentes();
        refrescarInventario();
    }

    public PanelInventario(ArbolRojoNegro arbol) {
        this(arbol, false, id -> true);
    }

    private void iniciarComponentes() {
        setLayout(new BorderLayout(0, 15));
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        // 1. CABECERA
        JLabel titulo = new JLabel("Inventario");
        TemaLogiMarket.titulo(titulo);
        JLabel subtitulo = new JLabel("Gestiona los productos y sus existencias.");
        TemaLogiMarket.textoSecundario(subtitulo);
        JPanel encabezado = new JPanel(new BorderLayout(0, 5));
        encabezado.add(titulo, BorderLayout.NORTH);
        encabezado.add(subtitulo, BorderLayout.SOUTH);
        JPanel cabecera = new JPanel(new BorderLayout(0, 15));
        cabecera.add(encabezado, BorderLayout.NORTH);
        cabecera.add(crearPanelEstadisticas(), BorderLayout.CENTER);
        cabecera.add(crearBarraBusqueda(), BorderLayout.SOUTH);
        add(cabecera, BorderLayout.NORTH);

        // 2. TABLA
        String[] columnas = {"ID", "Nombre", "Categoría", "Precio", "Stock", "Estado"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        tabla = new JTable(modeloTabla);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setRowHeight(40);
        tabla.setFillsViewportHeight(true);
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.getTableHeader().setFont(tabla.getTableHeader().getFont().deriveFont(Font.BOLD));
        int[] anchos = {90, 220, 140, 90, 70, 110};
        for (int i = 0; i < anchos.length; i++) {
            tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }
        configurarRenderizadores();
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        // 3. PIE DEL PANEL
        lblResultado = new JLabel(" ");
        TemaLogiMarket.textoSecundario(lblResultado);
        JPanel pie = new JPanel(new BorderLayout(0, 8));
        pie.add(lblResultado, BorderLayout.NORTH);
        pie.add(crearBarraAcciones(), BorderLayout.SOUTH);
        add(pie, BorderLayout.SOUTH);
    }

    public void cargarProductos() {
        tabla.clearSelection();
        modeloTabla.setRowCount(0);
        if (idBuscado != null) {
            Producto p = arbol.buscar(idBuscado);
            if (p != null) {
                agregarFila(p);
                lblResultado.setText("1 producto encontrado");
            } else {
                lblResultado.setText("No existe un producto con ID " + idBuscado);
            }
        } else {
            ArrayList<Producto> lista = arbol.inorden();
            if (cmbOrden.getSelectedIndex() == 1) {
                QuickSort.ordenarPorNombre(lista);
            }
            for (Producto p : lista) {
                agregarFila(p);
            }
            lblResultado.setText(lista.size() + " productos encontrados");
        }
        actualizarBotones();
    }

    private void agregarFila(Producto p) {
        modeloTabla.addRow(new Object[]{p.getId(), p.getNombre(), p.getCategoria(), p.getPrecio(), p.getStock(), p.getEstado()});
    }

    private JPanel crearBarraBusqueda() {
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        txtBuscar = new JTextField(15);
        txtBuscar.putClientProperty("JTextField.placeholderText", "Buscar por ID");
        JButton btnBuscar = new JButton("Buscar");
        JButton btnMostrarTodos = new JButton("Mostrar todos");
        cmbOrden = new JComboBox<>(new String[]{"Por ID", "Por nombre"});
        barra.add(txtBuscar);
        barra.add(btnBuscar);
        barra.add(btnMostrarTodos);
        barra.add(new JLabel("Ordenar:"));
        barra.add(cmbOrden);
        btnBuscar.addActionListener(e -> buscarProducto());
        txtBuscar.addActionListener(e -> buscarProducto());
        btnMostrarTodos.addActionListener(e -> mostrarTodos());
        cmbOrden.addActionListener(e -> cargarProductos());
        return barra;
    }

    private void buscarProducto() {
        try {
            int id = Integer.parseInt(txtBuscar.getText().trim());
            if (id <= 0) {
                throw new NumberFormatException();
            }
            idBuscado = id;
            cargarProductos();
        } catch (NumberFormatException e) {
            mostrarError("Ingrese un ID entero positivo.");
        }
    }

    private void mostrarTodos() {
        idBuscado = null;
        txtBuscar.setText("");
        cargarProductos();
    }

    private JPanel crearBarraAcciones() {
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton btnRegistrar = new JButton("Nuevo producto");
        btnEditar = new JButton("Editar");
        btnReponer = new JButton("Reponer");
        btnDescontar = new JButton("Descontar");
        btnEliminar = new JButton("Eliminar");
        TemaLogiMarket.botonPrincipal(btnRegistrar);
        TemaLogiMarket.botonPeligro(btnEliminar);
        btnRegistrar.addActionListener(e -> registrarProducto());
        btnEditar.addActionListener(e -> editarProducto());
        btnReponer.addActionListener(e -> gestionarStock(true));
        btnDescontar.addActionListener(e -> gestionarStock(false));
        btnEliminar.addActionListener(e -> eliminarProducto());
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                actualizarBotones();
            }
        });
        barra.add(btnEditar);
        barra.add(btnReponer);
        barra.add(btnDescontar);
        barra.add(btnEliminar);
        barra.add(btnRegistrar);
        actualizarBotones();
        return barra;
    }

    private void actualizarBotones() {
        int fila = tabla.getSelectedRow();
        Producto p = null;
        if (fila >= 0 && fila < tabla.getRowCount()) {
            int id = (int) modeloTabla.getValueAt(tabla.convertRowIndexToModel(fila), 0);
            p = arbol.buscar(id);
        }
        btnEditar.setEnabled(p != null);
        btnReponer.setEnabled(p != null);
        btnDescontar.setEnabled(p != null && p.getStock() > 0);
        btnEliminar.setEnabled(p != null && esAdministrador);
        btnEliminar.setToolTipText(esAdministrador ? null : "Disponible solo para administradores");
        btnDescontar.setToolTipText(p != null && p.getStock() == 0 ? "Producto agotado" : null);
    }

    private void registrarProducto() {
        Window ventana = SwingUtilities.getWindowAncestor(this);
        DialogoProducto dialogo = new DialogoProducto(ventana, arbol, null);
        dialogo.setVisible(true);
        if (dialogo.isGuardado()) {
            mostrarTodos();
            actualizarEstadisticas();
        }
    }

    private Producto obtenerProductoSeleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila == -1) {
            mostrarError("Seleccione un producto de la tabla.");
            return null;
        }
        int filaModelo = tabla.convertRowIndexToModel(fila);
        int id = (int) modeloTabla.getValueAt(filaModelo, 0);
        Producto producto = arbol.buscar(id);
        if (producto == null) {
            mostrarError("El producto ya no existe en el inventario.");
            refrescarInventario();
        }
        return producto;
    }

    private void editarProducto() {
        Producto producto = obtenerProductoSeleccionado();
        if (producto == null) {
            return;
        }
        Window ventana = SwingUtilities.getWindowAncestor(this);
        DialogoProducto dialogo = new DialogoProducto(ventana, arbol, producto);
        dialogo.setVisible(true);
        if (dialogo.isGuardado()) {
            refrescarInventario();
        }
    }

    private void gestionarStock(boolean reponer) {
        Producto producto = obtenerProductoSeleccionado();
        if (producto == null) {
            return;
        }
        if (!reponer && producto.getStock() == 0) {
            mostrarError("El producto está agotado. No hay stock para descontar.");
            return;
        }
        String accion = reponer ? "Reponer stock" : "Descontar stock";
        String mensaje = "Producto: " + producto.getNombre() + "\nStock actual: " + producto.getStock() + "\nIngrese la cantidad de unidades:";
        String entrada = JOptionPane.showInputDialog(this, mensaje, accion, JOptionPane.QUESTION_MESSAGE);
        if (entrada == null) {
            return;
        }
        try {
            int cantidad = Integer.parseInt(entrada.trim());
            if (reponer) {
                arbol.reponerStock(producto.getId(), cantidad);
            } else {
                arbol.descontarStock(producto.getId(), cantidad);
            }
            refrescarInventario();
        } catch (NumberFormatException e) {
            mostrarError("Ingrese una cantidad entera válida.");
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
        }
    }

    private void eliminarProducto() {
        if (!esAdministrador) {
            mostrarError("Solo el administrador puede eliminar productos.");
            return;
        }
        Producto producto = obtenerProductoSeleccionado();
        if (producto == null) {
            return;
        }
        if (tienePedidoActivo.test(producto.getId())) {
            mostrarError("No se puede eliminar el producto porque pertenece a un pedido activo.");
            return;
        }
        String mensaje = "¿Está seguro de eliminar este producto?\n\nID: " + producto.getId() + "\nNombre: " + producto.getNombre() + "\nStock: " + producto.getStock() + "\n\nEsta acción no se puede deshacer.";
        int respuesta = JOptionPane.showConfirmDialog(this, mensaje, "Confirmar eliminación", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            arbol.eliminar(producto.getId());
            if (arbol.buscar(producto.getId()) != null) {
                mostrarError("No se pudo eliminar el producto.");
                return;
            }
            refrescarInventario();
            JOptionPane.showMessageDialog(this, "Producto eliminado correctamente.");
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
        }
    }

    private JPanel crearIndicador(String titulo, JLabel valor) {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(TemaLogiMarket.SUPERFICIE);
        panel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(TemaLogiMarket.BORDE), BorderFactory.createEmptyBorder(16, 18, 16, 18)));
        JLabel etiqueta = new JLabel(titulo);
        TemaLogiMarket.textoSecundario(etiqueta);
        valor.setFont(valor.getFont().deriveFont(Font.BOLD, 30f));
        valor.setForeground(TemaLogiMarket.TEXTO);
        panel.add(etiqueta, BorderLayout.NORTH);
        panel.add(valor, BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearPanelEstadisticas() {
        JPanel panel = new JPanel(new GridLayout(1, 4, 12, 0));
        lblTotal = new JLabel("0");
        lblDisponibles = new JLabel("0");
        lblAgotados = new JLabel("0");
        lblUnidades = new JLabel("0");
        panel.add(crearIndicador("Productos registrados", lblTotal));
        panel.add(crearIndicador("Disponibles", lblDisponibles));
        panel.add(crearIndicador("Agotados", lblAgotados));
        panel.add(crearIndicador("Unidades en stock", lblUnidades));
        lblDisponibles.setForeground(TemaLogiMarket.EXITO);
        lblAgotados.setForeground(TemaLogiMarket.ERROR);
        return panel;
    }

    private void actualizarEstadisticas() {
        int disponibles = 0, agotados = 0;
        long unidades = 0;
        ArrayList<Producto> productos = arbol.inorden();
        for (Producto producto : productos) {
            unidades += producto.getStock();
            if (producto.getStock() == 0) {
                agotados++;
            } else {
                disponibles++;
            }
        }
        lblTotal.setText(String.valueOf(productos.size()));
        lblDisponibles.setText(String.valueOf(disponibles));
        lblAgotados.setText(String.valueOf(agotados));
        lblUnidades.setText(String.valueOf(unidades));
    }

    private void configurarRenderizadores() {
        DefaultTableCellRenderer centrado = new DefaultTableCellRenderer();
        centrado.setHorizontalAlignment(SwingConstants.CENTER);
        tabla.getColumnModel().getColumn(0).setCellRenderer(centrado);
        tabla.getColumnModel().getColumn(4).setCellRenderer(centrado);
        tabla.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            protected void setValue(Object valor) {
                setHorizontalAlignment(SwingConstants.RIGHT);
                if (valor instanceof Number) {
                    setText(String.format(java.util.Locale.US, "S/ %.2f", ((Number) valor).doubleValue()));
                } else {
                    super.setValue(valor);
                }
            }
        });
        tabla.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean seleccionado, boolean foco, int fila, int columna) {
                super.getTableCellRendererComponent(tabla, valor, seleccionado, foco, fila, columna);
                setHorizontalAlignment(SwingConstants.CENTER);
                setFont(tabla.getFont().deriveFont(Font.BOLD));
                setForeground("AGOTADO".equals(String.valueOf(valor)) ? TemaLogiMarket.ERROR : TemaLogiMarket.EXITO);
                return this;
            }
        });
    }

    public void refrescarInventario() {
        cargarProductos();
        actualizarEstadisticas();
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.WARNING_MESSAGE);
    }
}
