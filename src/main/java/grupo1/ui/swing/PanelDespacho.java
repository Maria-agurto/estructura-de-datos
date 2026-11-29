package grupo1.ui.swing;

import grupo1.modelo.Pedido;
import grupo1.modelo.Usuario;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;

public class PanelDespacho extends JPanel {

    public interface AccionesDespacho {
        ResultadoDespacho solicitarSiguientePedido(Usuario repartidor);
        boolean confirmarEntrega(String codigoPedido, Usuario repartidor);
    }

    public static class TramoRuta {
        private final int orden;
        private final String origen;
        private final String destino;
        private final int tiempoMinutos;

        public TramoRuta(int orden, String origen, String destino, int tiempoMinutos) {
            this.orden = orden;
            this.origen = origen;
            this.destino = destino;
            this.tiempoMinutos = tiempoMinutos;
        }

        public int getOrden() { return orden; }
        public String getOrigen() { return origen; }
        public String getDestino() { return destino; }
        public int getTiempoMinutos() { return tiempoMinutos; }
    }

    public static class ResultadoDespacho {
        private final Pedido pedido;
        private final List<TramoRuta> tramos;
        private final int tiempoTotalMinutos;
        private final String mensajeError;

        public ResultadoDespacho(Pedido pedido, List<TramoRuta> tramos, int tiempoTotalMinutos, String mensajeError) {
            this.pedido = pedido;
            this.tramos = tramos;
            this.tiempoTotalMinutos = tiempoTotalMinutos;
            this.mensajeError = mensajeError;
        }

        public Pedido getPedido() { return pedido; }
        public List<TramoRuta> getTramos() { return tramos; }
        public int getTiempoTotalMinutos() { return tiempoTotalMinutos; }
        public String getMensajeError() { return mensajeError; }
    }

    private final AccionesDespacho servicioDespacho;
    private Usuario usuarioActual;
    private String codigoPedidoActivo;

    private final JButton btnSolicitar;
    private final JButton btnConfirmarEntrega;
    private final JLabel lblPedidoActivo;
    private final JLabel lblDestinoActivo;
    private final JLabel lblEstadoActivo;
    private final JLabel lblTiempoTotal;
    private final DefaultTableModel modeloTablaRuta;

    public PanelDespacho(AccionesDespacho servicioDespacho) {
        this.servicioDespacho = servicioDespacho;

        setLayout(new BorderLayout(16, 16));
        setBackground(TemaLogiMarket.FONDO);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        // Encabezado y barra de acciones
        JPanel bloqueSuperior = new JPanel(new BorderLayout(0, 12));
        bloqueSuperior.setOpaque(false);

        JPanel encabezado = new JPanel(new BorderLayout(0, 2));
        encabezado.setOpaque(false);
        JLabel lblTitulo = new JLabel("Despacho y Hoja de Ruta");
        TemaLogiMarket.titulo(lblTitulo);
        JLabel lblSubtitulo = new JLabel("Asignacion 1 a 1 desde Almacen Central calculada con Dijkstra");
        TemaLogiMarket.textoSecundario(lblSubtitulo);
        encabezado.add(lblTitulo, BorderLayout.NORTH);
        encabezado.add(lblSubtitulo, BorderLayout.SOUTH);
        bloqueSuperior.add(encabezado, BorderLayout.NORTH);

        JPanel panelAcciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 12));
        panelAcciones.setBackground(TemaLogiMarket.SUPERFICIE);
        panelAcciones.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(TemaLogiMarket.BORDE),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)
        ));

        btnSolicitar = new JButton("Solicitar Siguiente Despacho");
        TemaLogiMarket.botonPrincipal(btnSolicitar);

        btnConfirmarEntrega = new JButton("Confirmar Entrega");
        TemaLogiMarket.botonPrincipal(btnConfirmarEntrega);
        btnConfirmarEntrega.setEnabled(false);

        panelAcciones.add(btnSolicitar);
        panelAcciones.add(btnConfirmarEntrega);

        bloqueSuperior.add(panelAcciones, BorderLayout.CENTER);
        add(bloqueSuperior, BorderLayout.NORTH);

        // Centro: resumen del pedido asignado y tabla de tramos
        JPanel panelCentro = new JPanel(new BorderLayout(0, 14));
        panelCentro.setOpaque(false);

        JPanel panelResumen = new JPanel(new GridLayout(2, 2, 16, 10));
        panelResumen.setBackground(TemaLogiMarket.SUPERFICIE);
        panelResumen.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(TemaLogiMarket.BORDE),
                BorderFactory.createEmptyBorder(16, 20, 16, 20)
        ));

        lblPedidoActivo = new JLabel("Pedido: Ninguno");
        lblDestinoActivo = new JLabel("Destino: -");
        lblEstadoActivo = new JLabel("Estado: Disponible");
        lblTiempoTotal = new JLabel("Tiempo total estimado: -");

        Font fuenteResumen = lblPedidoActivo.getFont().deriveFont(Font.BOLD, 13f);
        lblPedidoActivo.setFont(fuenteResumen);
        lblDestinoActivo.setFont(fuenteResumen);
        lblEstadoActivo.setFont(fuenteResumen);
        lblTiempoTotal.setFont(fuenteResumen);

        panelResumen.add(lblPedidoActivo);
        panelResumen.add(lblDestinoActivo);
        panelResumen.add(lblEstadoActivo);
        panelResumen.add(lblTiempoTotal);

        panelCentro.add(panelResumen, BorderLayout.NORTH);

        String[] columnas = {"Tramo", "Punto de Origen", "Punto de Destino", "Tiempo (min)"};
        modeloTablaRuta = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable tablaRuta = new JTable(modeloTablaRuta);
        JScrollPane scrollRuta = new JScrollPane(tablaRuta);
        scrollRuta.setBorder(BorderFactory.createLineBorder(TemaLogiMarket.BORDE));
        scrollRuta.getViewport().setBackground(TemaLogiMarket.SUPERFICIE);

        panelCentro.add(scrollRuta, BorderLayout.CENTER);
        add(panelCentro, BorderLayout.CENTER);

        btnSolicitar.addActionListener(e -> solicitarDespacho());
        btnConfirmarEntrega.addActionListener(e -> confirmarEntrega());
    }

    public void setUsuarioActual(Usuario usuario) {
        boolean cambioUsuario = this.usuarioActual == null || usuario == null
                || !this.usuarioActual.getUsername().equals(usuario.getUsername());
        this.usuarioActual = usuario;
        if (cambioUsuario) {
            limpiarVistaDespacho();
        }
    }

    private void solicitarDespacho() {
        if (usuarioActual == null) {
            JOptionPane.showMessageDialog(this, "Debe iniciar sesion para solicitar un despacho.",
                    "Sesion requerida", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (codigoPedidoActivo != null) {
            JOptionPane.showMessageDialog(this,
                    "Ya tiene un pedido asignado (" + codigoPedidoActivo + "). Confirme su entrega antes de tomar otro.",
                    "Despacho 1 a 1", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (servicioDespacho == null) {
            JOptionPane.showMessageDialog(this, "El servicio de despacho aun no esta conectado.",
                    "Integracion pendiente", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        ResultadoDespacho resultado = servicioDespacho.solicitarSiguientePedido(usuarioActual);
        if (resultado == null) {
            JOptionPane.showMessageDialog(this, "No hay pedidos pendientes en la cola de prioridad.",
                    "Sin pedidos", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        if (resultado.getMensajeError() != null && !resultado.getMensajeError().isEmpty()) {
            JOptionPane.showMessageDialog(this, resultado.getMensajeError(),
                    "No se pudo asignar el despacho", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Pedido pedido = resultado.getPedido();
        this.codigoPedidoActivo = pedido.getCodigo();

        lblPedidoActivo.setText("Pedido: " + pedido.getCodigo());
        String destino = "nodo " + pedido.getIdNodoDestino();
        if (resultado.getTramos() != null && !resultado.getTramos().isEmpty()) {
            destino = resultado.getTramos().get(resultado.getTramos().size() - 1).getDestino();
        }
        lblDestinoActivo.setText("Destino: " + destino);
        lblEstadoActivo.setText("Estado: ASIGNADO (" + usuarioActual.getNombreCompleto() + ")");
        lblEstadoActivo.setForeground(TemaLogiMarket.EXITO);
        lblTiempoTotal.setText("Tiempo total estimado: " + resultado.getTiempoTotalMinutos() + " min");

        modeloTablaRuta.setRowCount(0);
        if (resultado.getTramos() != null) {
            for (TramoRuta tramo : resultado.getTramos()) {
                modeloTablaRuta.addRow(new Object[]{
                        tramo.getOrden(),
                        tramo.getOrigen(),
                        tramo.getDestino(),
                        tramo.getTiempoMinutos()
                });
            }
        }

        btnSolicitar.setEnabled(false);
        btnConfirmarEntrega.setEnabled(true);
    }

    private void confirmarEntrega() {
        if (codigoPedidoActivo == null || servicioDespacho == null) {
            return;
        }

        int confirmacion = JOptionPane.showConfirmDialog(this,
                "Desea confirmar la entrega del pedido " + codigoPedidoActivo + "?",
                "Confirmar entrega", JOptionPane.YES_NO_OPTION);

        if (confirmacion != JOptionPane.YES_OPTION) {
            return;
        }

        boolean ok = servicioDespacho.confirmarEntrega(codigoPedidoActivo, usuarioActual);
        if (ok) {
            JOptionPane.showMessageDialog(this,
                    "Pedido " + codigoPedidoActivo + " marcado como ENTREGADO.",
                    "Entrega confirmada", JOptionPane.INFORMATION_MESSAGE);
            limpiarVistaDespacho();
        } else {
            JOptionPane.showMessageDialog(this,
                    "No se pudo confirmar la entrega del pedido " + codigoPedidoActivo + ".",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void limpiarVistaDespacho() {
        this.codigoPedidoActivo = null;
        lblPedidoActivo.setText("Pedido: Ninguno");
        lblDestinoActivo.setText("Destino: -");
        lblEstadoActivo.setText("Estado: Disponible");
        lblEstadoActivo.setForeground(TemaLogiMarket.TEXTO);
        lblTiempoTotal.setText("Tiempo total estimado: -");
        modeloTablaRuta.setRowCount(0);
        btnSolicitar.setEnabled(true);
        btnConfirmarEntrega.setEnabled(false);
    }
}
