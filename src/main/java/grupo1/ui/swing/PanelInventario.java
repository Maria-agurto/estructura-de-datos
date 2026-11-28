package grupo1.ui.swing;

import grupo1.estructuras.arbol.ArbolRojoNegro;
import grupo1.modelo.Producto;
import grupo1.estructuras.ordenamiento.QuickSort;
import java.util.ArrayList;

import java.awt.FlowLayout;
import java.awt.BorderLayout;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class PanelInventario extends JPanel {

    private final ArbolRojoNegro arbol;
    private JTable tabla;
    private DefaultTableModel modeloTabla;
    private JTextField txtBuscar;
    private JComboBox<String> cmbOrden;
    private JLabel lblResultado;

private Integer idBuscado = null;

    public PanelInventario(ArbolRojoNegro arbol) {
        this.arbol = arbol;

        iniciarComponentes();
        cargarProductos();
    }

    private void iniciarComponentes() {
        setLayout(new BorderLayout(0, 15));
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JLabel titulo = new JLabel("Inventario");

        titulo.setFont(titulo.getFont().deriveFont(java.awt.Font.BOLD, 24f));
        
        JPanel cabecera = new JPanel(new BorderLayout(0, 15));
        cabecera.add(titulo, BorderLayout.NORTH);
        cabecera.add(crearBarraBusqueda(),BorderLayout.CENTER);

        add(cabecera, BorderLayout.NORTH);
        String[] columnas = {
            "ID", "Nombre", "Categoria",
            "Precio", "Stock", "Estado"
        };

        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        tabla = new JTable(modeloTabla);
        tabla.setRowHeight(36);
        tabla.setFillsViewportHeight(true);

        JScrollPane scroll = new JScrollPane(tabla);
        lblResultado = new JLabel(" ");
        add(lblResultado, BorderLayout.SOUTH);
        add(scroll, BorderLayout.CENTER);
    }

    public void cargarProductos() {
       modeloTabla.setRowCount(0);

       // Caso 1: existe una busqueda activa
       if (idBuscado != null) {
           Producto p = arbol.buscar(idBuscado);
           if (p != null) {
               agregarFila(p);
               lblResultado.setText("1 producto encontrado");
           } else {
               lblResultado.setText("No existe un producto con ID " + idBuscado);
           }
           return;
       }

       // Caso 2: mostrar todo el catalogo
        ArrayList<Producto> lista = arbol.inorden();
        if (cmbOrden.getSelectedIndex() == 1) {
           QuickSort.ordenarPorNombre(lista);
        }
        for (Producto p : lista) {
           agregarFila(p);
        }
        lblResultado.setText(lista.size() + " productos encontrados");
   }
    
    private void agregarFila(Producto p) {
        modeloTabla.addRow(new Object[]{
            p.getId(),
            p.getNombre(),
            p.getCategoria(),
            p.getPrecio(),
            p.getStock(),
            p.getEstado()
        });
    }
    
    private JPanel crearBarraBusqueda() {
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));

        txtBuscar = new JTextField(15);

        JButton btnBuscar = new JButton("Buscar");
        JButton btnMostrarTodos = new JButton("Mostrar todos");

        cmbOrden = new JComboBox<>(new String[]{
            "Por ID",
            "Por nombre"
        });

        barra.add(new JLabel("ID:"));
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
        String texto = txtBuscar.getText().trim();

        try {
            int id = Integer.parseInt(texto);
            if (id <= 0) {
                throw new NumberFormatException();
            }
            idBuscado = id;
            cargarProductos();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Ingrese un ID entero positivo.",
                    "ID invalido",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }
    private void mostrarTodos() {
        idBuscado = null;
        txtBuscar.setText("");
        cargarProductos();
    }
}