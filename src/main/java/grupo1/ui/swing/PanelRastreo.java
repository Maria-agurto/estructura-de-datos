package grupo1.ui.swing;

import grupo1.estructuras.grafo.Grafo;
import grupo1.estructuras.hash.TablaHash;
import grupo1.modelo.Pedido;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

public class PanelRastreo extends JPanel {

    private final TablaHash<String, Pedido> tablaPedidos;
    private final Grafo grafo;

    private final JTextField txtCodigo;
    private final JLabel lblCodigoValor;
    private final JLabel lblEstadoValor;
    private final JLabel lblDestinoValor;
    private final JLabel lblRepartidorValor;
    private final JLabel lblTiempoValor;
    private final JTextArea txtDetalle;

    public PanelRastreo(TablaHash<String, Pedido> tablaPedidos, Grafo grafo) {
        this.grafo = grafo;
        this.tablaPedidos = tablaPedidos;

        setLayout(new BorderLayout(16, 16));
        setBackground(TemaLogiMarket.FONDO);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        // Encabezado y barra de busqueda
        JPanel bloqueSuperior = new JPanel(new BorderLayout(0, 12));
        bloqueSuperior.setOpaque(false);

        JPanel encabezado = new JPanel(new BorderLayout(0, 2));
        encabezado.setOpaque(false);
        JLabel lblTitulo = new JLabel("Rastreo de Pedidos");
        TemaLogiMarket.titulo(lblTitulo);
        JLabel lblSubtitulo = new JLabel("Consulta directa por codigo mediante tabla hash O(1)");
        TemaLogiMarket.textoSecundario(lblSubtitulo);
        encabezado.add(lblTitulo, BorderLayout.NORTH);
        encabezado.add(lblSubtitulo, BorderLayout.SOUTH);
        bloqueSuperior.add(encabezado, BorderLayout.NORTH);

        JPanel panelBusqueda = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 12));
        panelBusqueda.setBackground(TemaLogiMarket.SUPERFICIE);
        panelBusqueda.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(TemaLogiMarket.BORDE),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)
        ));

        JLabel lblBuscar = new JLabel("Codigo de pedido:");
        lblBuscar.setFont(lblBuscar.getFont().deriveFont(Font.BOLD));
        panelBusqueda.add(lblBuscar);

        txtCodigo = new JTextField(18);
        panelBusqueda.add(txtCodigo);

        JButton btnBuscar = new JButton("Buscar");
        TemaLogiMarket.botonPrincipal(btnBuscar);
        JButton btnLimpiar = new JButton("Limpiar");
        panelBusqueda.add(btnBuscar);
        panelBusqueda.add(btnLimpiar);

        bloqueSuperior.add(panelBusqueda, BorderLayout.CENTER);
        add(bloqueSuperior, BorderLayout.NORTH);

        // Tarjeta central con ficha tecnica
        JPanel panelFicha = new JPanel(new GridBagLayout());
        panelFicha.setBackground(TemaLogiMarket.SUPERFICIE);
        panelFicha.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(TemaLogiMarket.BORDE),
                BorderFactory.createEmptyBorder(20, 24, 20, 24)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.anchor = GridBagConstraints.WEST;

        lblCodigoValor = crearEtiquetaValor();
        lblEstadoValor = crearEtiquetaValor();
        lblDestinoValor = crearEtiquetaValor();
        lblRepartidorValor = crearEtiquetaValor();
        lblTiempoValor = crearEtiquetaValor();

        agregarFilaFicha(panelFicha, gbc, 0, "Codigo:", lblCodigoValor);
        agregarFilaFicha(panelFicha, gbc, 1, "Estado actual:", lblEstadoValor);
        agregarFilaFicha(panelFicha, gbc, 2, "Destino:", lblDestinoValor);
        agregarFilaFicha(panelFicha, gbc, 3, "Repartidor asignado:", lblRepartidorValor);
        agregarFilaFicha(panelFicha, gbc, 4, "Tiempo estimado:", lblTiempoValor);

        JLabel lblDetalleTitulo = new JLabel("Detalle completo del pedido");
        lblDetalleTitulo.setFont(lblDetalleTitulo.getFont().deriveFont(Font.BOLD));
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(16, 8, 6, 8);
        panelFicha.add(lblDetalleTitulo, gbc);

        txtDetalle = new JTextArea();
        txtDetalle.setEditable(false);
        txtDetalle.setBackground(TemaLogiMarket.FONDO);
        txtDetalle.setForeground(TemaLogiMarket.TEXTO);
        txtDetalle.setFont(new Font("Monospaced", Font.PLAIN, 12));
        txtDetalle.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        JScrollPane scrollDetalle = new JScrollPane(txtDetalle);
        scrollDetalle.setBorder(BorderFactory.createLineBorder(TemaLogiMarket.BORDE));
        scrollDetalle.setPreferredSize(new Dimension(500, 180));

        gbc.gridy = 6;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(0, 8, 8, 8);
        panelFicha.add(scrollDetalle, gbc);

        add(panelFicha, BorderLayout.CENTER);

        btnBuscar.addActionListener(e -> buscarPedido());
        txtCodigo.addActionListener(e -> buscarPedido());
        btnLimpiar.addActionListener(e -> limpiarResultados());
    }

    private JLabel crearEtiquetaValor() {
        JLabel lbl = new JLabel("-");
        lbl.setFont(lbl.getFont().deriveFont(Font.BOLD, 13f));
        lbl.setForeground(TemaLogiMarket.TEXTO);
        return lbl;
    }

    private void agregarFilaFicha(JPanel panel, GridBagConstraints gbc, int fila, String titulo, JLabel valor) {
        JLabel lblTitulo = new JLabel(titulo);
        TemaLogiMarket.textoSecundario(lblTitulo);

        gbc.gridx = 0;
        gbc.gridy = fila;
        gbc.gridwidth = 1;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        panel.add(lblTitulo, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(valor, gbc);
    }

    private void buscarPedido() {
        String codigo = txtCodigo.getText().trim().toUpperCase();
        if (codigo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese un codigo de pedido (ejemplo: PED-0001).",
                    "Validacion", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Pedido pedido = tablaPedidos.buscar(codigo);
        if (pedido == null) {
            limpiarCamposFicha();
            JOptionPane.showMessageDialog(this, "No se encontro ningun pedido con el codigo: " + codigo,
                    "Sin resultados", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        mostrarPedido(pedido);
    }

    private void mostrarPedido(Pedido pedido) {
        lblCodigoValor.setText(valorSeguro(pedido.getCodigo()));
        lblEstadoValor.setText(pedido.getEstado() != null ? pedido.getEstado().toString() : "-");
        lblDestinoValor.setText(nombreDestino(pedido.getIdNodoDestino()));

        String repartidor = pedido.getRepartidor();
        lblRepartidorValor.setText(repartidor != null && !repartidor.isEmpty() ? repartidor : "Sin asignar");

        Integer tiempo = pedido.getTiempoEstimadoMin();
        lblTiempoValor.setText(tiempo != null && tiempo > 0 ? tiempo + " minutos" : "Pendiente de calculo");

        txtDetalle.setText(pedido.toString());
        txtDetalle.setCaretPosition(0);
    }

    private String nombreDestino(int idNodo) {
        if (grafo != null && grafo.existeNodo(idNodo)) {
            return grafo.getNombre(idNodo) + " (nodo " + idNodo + ")";
        }
        return "Nodo " + idNodo;
    }

    private String valorSeguro(String texto) {
        return (texto != null && !texto.isEmpty()) ? texto : "-";
    }

    private void limpiarCamposFicha() {
        lblCodigoValor.setText("-");
        lblEstadoValor.setText("-");
        lblDestinoValor.setText("-");
        lblRepartidorValor.setText("-");
        lblTiempoValor.setText("-");
        txtDetalle.setText("");
    }

    public void limpiarResultados() {
        txtCodigo.setText("");
        limpiarCamposFicha();
    }
}
