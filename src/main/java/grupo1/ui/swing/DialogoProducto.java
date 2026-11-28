package grupo1.ui.swing;

import grupo1.estructuras.arbol.ArbolRojoNegro;
import grupo1.modelo.Producto;
import java.awt.*;
import javax.swing.*;

public class DialogoProducto extends JDialog {
    private final ArbolRojoNegro arbol;
    private final Producto original;
    private JTextField txtId, txtNombre, txtCategoria, txtPrecio, txtStock;
    private boolean guardado = false;

    public DialogoProducto(Window propietario, ArbolRojoNegro arbol, Producto original) {
        super(propietario, original == null ? "Nuevo producto" : "Editar producto", ModalityType.APPLICATION_MODAL);
        this.arbol = arbol;
        this.original = original;
        iniciarComponentes();
        if (original != null) {
            cargarDatos();
        }
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);
        pack();
        setLocationRelativeTo(propietario);
    }

    private void iniciarComponentes() {
        JPanel contenido = new JPanel(new BorderLayout(0, 20));
        contenido.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        txtId = new JTextField(20);
        txtNombre = new JTextField(20);
        txtCategoria = new JTextField(20);
        txtPrecio = new JTextField(20);
        txtStock = new JTextField("0", 20);
        txtId.putClientProperty("JTextField.placeholderText", "Código único");
        txtNombre.putClientProperty("JTextField.placeholderText", "Nombre del producto");
        txtCategoria.putClientProperty("JTextField.placeholderText", "Ej. Abarrotes");
        txtPrecio.putClientProperty("JTextField.placeholderText", "0.00");
        JPanel formulario = new JPanel(new GridLayout(5, 2, 12, 12));
        formulario.add(new JLabel("ID:"));
        formulario.add(txtId);
        formulario.add(new JLabel("Nombre:"));
        formulario.add(txtNombre);
        formulario.add(new JLabel("Categoría:"));
        formulario.add(txtCategoria);
        formulario.add(new JLabel("Precio (S/):"));
        formulario.add(txtPrecio);
        formulario.add(new JLabel(original == null ? "Stock inicial:" : "Stock actual:"));
        formulario.add(txtStock);
        JButton btnCancelar = new JButton("Cancelar");
        JButton btnGuardar = new JButton(original == null ? "Registrar" : "Guardar cambios");
        TemaLogiMarket.botonPrincipal(btnGuardar);
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botones.add(btnCancelar);
        botones.add(btnGuardar);
        btnCancelar.addActionListener(e -> dispose());
        btnGuardar.addActionListener(e -> guardar());
        getRootPane().setDefaultButton(btnGuardar);
        contenido.add(formulario, BorderLayout.CENTER);
        contenido.add(botones, BorderLayout.SOUTH);
        setContentPane(contenido);
    }

    private void cargarDatos() {
        txtId.setText(String.valueOf(original.getId()));
        txtNombre.setText(original.getNombre());
        txtCategoria.setText(original.getCategoria());
        txtPrecio.setText(String.valueOf(original.getPrecio()));
        txtStock.setText(String.valueOf(original.getStock()));
        txtId.setEditable(false);
        txtStock.setEditable(false);
        txtId.setEnabled(false);
        txtStock.setEnabled(false);
    }

    private void guardar() {
        try {
            int id = Integer.parseInt(txtId.getText().trim());
            String nombre = txtNombre.getText().trim();
            String categoria = txtCategoria.getText().trim();
            double precio = Double.parseDouble(txtPrecio.getText().trim().replace(',', '.'));
            int stock = original == null ? Integer.parseInt(txtStock.getText().trim()) : original.getStock();
            if (!Double.isFinite(precio)) {
                throw new IllegalArgumentException("Ingrese un precio válido.");
            }
            if (nombre.matches("(?s).*[|\\r\\n].*") || categoria.matches("(?s).*[|\\r\\n].*")) {
                throw new IllegalArgumentException("El nombre y la categoría no pueden contener separadores ni saltos de línea.");
            }
            Producto validado = new Producto(id, nombre, categoria, precio, stock);
            if (original == null) {
                arbol.insertar(validado);
            } else {
                original.setNombre(validado.getNombre());
                original.setCategoria(validado.getCategoria());
                original.setPrecio(validado.getPrecio());
            }
            guardado = true;
            dispose();
        } catch (NumberFormatException e) {
            mostrarError("Ingrese valores numéricos válidos.");
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
        }
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Datos inválidos", JOptionPane.WARNING_MESSAGE);
    }

    public boolean isGuardado() {
        return guardado;
    }
}
