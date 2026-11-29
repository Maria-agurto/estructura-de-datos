package grupo1.ui.swing;

import grupo1.estructuras.arbol.ArbolRojoNegro;
import grupo1.estructuras.grafo.Grafo;
import grupo1.estructuras.hash.TablaHash;
import grupo1.modelo.Pedido;
import grupo1.modelo.Rol;
import grupo1.modelo.Usuario;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.function.Function;
import java.util.function.IntPredicate;

public class VentanaPrincipal extends JFrame {

    private static final String VISTA_LOGIN = "LOGIN";
    private static final String VISTA_SISTEMA = "SISTEMA";

    private static final String MODULO_INVENTARIO = "INVENTARIO";
    private static final String MODULO_PEDIDOS = "PEDIDOS";
    private static final String MODULO_DESPACHO = "DESPACHO";
    private static final String MODULO_RASTREO = "RASTREO";

    private final ArbolRojoNegro arbolProductos;
    private final IntPredicate tienePedidoActivo;
    private final Runnable accionGuardarAlCerrar;
    private final Function<Usuario, JPanel> fabricaPanelPedidos;

    private final CardLayout layoutRaiz;
    private final JPanel panelRaiz;

    private final CardLayout layoutModulos;
    private final JPanel panelContenedorModulos;

    private final PanelLogin panelLogin;
    private PanelInventario panelInventario;
    private JPanel panelPedidos;
    private final PanelRastreo panelRastreo;
    private final PanelDespacho panelDespacho;

    private final JLabel lblUsuarioSesion;
    private final JButton btnInventario;
    private final JButton btnPedidos;
    private final JButton btnDespacho;
    private final JButton btnRastreo;

    private Usuario usuarioActual;

    public VentanaPrincipal(
            ArbolRojoNegro arbolProductos,
            TablaHash<String, Usuario> tablaUsuarios,
            TablaHash<String, Pedido> tablaPedidos,
            Grafo grafo,
            IntPredicate tienePedidoActivo,
            Function<Usuario, JPanel> fabricaPanelPedidos,
            PanelDespacho.AccionesDespacho servicioDespacho,
            Runnable accionGuardarAlCerrar) {

        this.arbolProductos = arbolProductos;
        this.tienePedidoActivo = tienePedidoActivo;
        this.fabricaPanelPedidos = fabricaPanelPedidos;
        this.accionGuardarAlCerrar = accionGuardarAlCerrar;

        setTitle("LogiMarket - Sistema de Gestion Logistica");
        setSize(1140, 720);
        setMinimumSize(new Dimension(940, 620));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);

        layoutRaiz = new CardLayout();
        panelRaiz = new JPanel(layoutRaiz);

        // 1. Vista de Login
        panelLogin = new PanelLogin(tablaUsuarios, this::alIniciarSesion);
        panelRaiz.add(panelLogin, VISTA_LOGIN);

        // 2. Vista Principal del Sistema
        JPanel panelSistema = new JPanel(new BorderLayout());
        panelSistema.setBackground(TemaLogiMarket.FONDO);

        // Barra superior
        JPanel barraSuperior = new JPanel(new BorderLayout());
        barraSuperior.setBackground(TemaLogiMarket.SUPERFICIE);
        barraSuperior.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, TemaLogiMarket.BORDE),
                BorderFactory.createEmptyBorder(10, 18, 10, 18)
        ));

        JLabel lblMarca = new JLabel("LogiMarket");
        lblMarca.setFont(lblMarca.getFont().deriveFont(Font.BOLD, 18f));
        lblMarca.setForeground(TemaLogiMarket.PRINCIPAL);
        barraSuperior.add(lblMarca, BorderLayout.WEST);

        JPanel panelUsuarioDerecha = new JPanel();
        panelUsuarioDerecha.setOpaque(false);
        lblUsuarioSesion = new JLabel("Sin sesion");
        TemaLogiMarket.textoSecundario(lblUsuarioSesion);

        JButton btnCerrarSesion = new JButton("Cerrar Sesion");
        TemaLogiMarket.botonPeligro(btnCerrarSesion);
        btnCerrarSesion.addActionListener(e -> cerrarSesion());

        panelUsuarioDerecha.add(lblUsuarioSesion);
        panelUsuarioDerecha.add(Box.createHorizontalStrut(12));
        panelUsuarioDerecha.add(btnCerrarSesion);
        barraSuperior.add(panelUsuarioDerecha, BorderLayout.EAST);

        panelSistema.add(barraSuperior, BorderLayout.NORTH);

        // Menu lateral
        JPanel menuLateral = new JPanel();
        menuLateral.setLayout(new BoxLayout(menuLateral, BoxLayout.Y_AXIS));
        menuLateral.setBackground(TemaLogiMarket.SUPERFICIE);
        menuLateral.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, TemaLogiMarket.BORDE),
                BorderFactory.createEmptyBorder(18, 12, 18, 12)
        ));
        menuLateral.setPreferredSize(new Dimension(205, 0));

        btnInventario = crearBotonNavegacion("Inventario");
        btnPedidos = crearBotonNavegacion("Pedidos");
        btnDespacho = crearBotonNavegacion("Despacho y Rutas");
        btnRastreo = crearBotonNavegacion("Rastreo");

        btnInventario.addActionListener(e -> {
            if (panelInventario != null) {
                panelInventario.refrescarInventario();
            }
            mostrarModulo(MODULO_INVENTARIO, btnInventario);
        });
        btnPedidos.addActionListener(e -> {
            if (panelPedidos instanceof PanelPedidos) {
                ((PanelPedidos) panelPedidos).refrescarDatos();
            }
            mostrarModulo(MODULO_PEDIDOS, btnPedidos);
        });
        btnDespacho.addActionListener(e -> mostrarModulo(MODULO_DESPACHO, btnDespacho));
        btnRastreo.addActionListener(e -> mostrarModulo(MODULO_RASTREO, btnRastreo));

        menuLateral.add(btnInventario);
        menuLateral.add(Box.createVerticalStrut(8));
        menuLateral.add(btnPedidos);
        menuLateral.add(Box.createVerticalStrut(8));
        menuLateral.add(btnDespacho);
        menuLateral.add(Box.createVerticalStrut(8));
        menuLateral.add(btnRastreo);
        menuLateral.add(Box.createVerticalGlue());

        panelSistema.add(menuLateral, BorderLayout.WEST);

        // Contenedor de modulos
        layoutModulos = new CardLayout();
        panelContenedorModulos = new JPanel(layoutModulos);
        panelContenedorModulos.setBackground(TemaLogiMarket.FONDO);

        panelRastreo = new PanelRastreo(tablaPedidos, grafo);
        panelDespacho = new PanelDespacho(servicioDespacho);

        panelContenedorModulos.add(crearPanelPendiente("Modulo de Inventario"), MODULO_INVENTARIO);
        panelContenedorModulos.add(crearPanelPendiente("Modulo de Pedidos"), MODULO_PEDIDOS);
        panelContenedorModulos.add(panelDespacho, MODULO_DESPACHO);
        panelContenedorModulos.add(panelRastreo, MODULO_RASTREO);

        panelSistema.add(panelContenedorModulos, BorderLayout.CENTER);
        panelRaiz.add(panelSistema, VISTA_SISTEMA);

        setContentPane(panelRaiz);
        layoutRaiz.show(panelRaiz, VISTA_LOGIN);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                ejecutarCierreSeguro();
            }
        });
    }

    private JButton crearBotonNavegacion(String texto) {
        JButton boton = new JButton(texto);
        boton.setHorizontalAlignment(SwingConstants.LEFT);
        boton.setAlignmentX(Component.LEFT_ALIGNMENT);
        boton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        return boton;
    }

    private void mostrarModulo(String claveModulo, JButton botonActivo) {
        layoutModulos.show(panelContenedorModulos, claveModulo);
        actualizarEstiloNavegacion(botonActivo);
    }

    private void actualizarEstiloNavegacion(JButton activo) {
        JButton[] botones = {btnInventario, btnPedidos, btnDespacho, btnRastreo};
        for (JButton b : botones) {
            boolean esActivo = (b == activo);
            b.setBackground(esActivo ? TemaLogiMarket.SELECCION : TemaLogiMarket.SUPERFICIE);
            b.setForeground(esActivo ? TemaLogiMarket.PRINCIPAL : TemaLogiMarket.TEXTO);
            b.setFont(b.getFont().deriveFont(esActivo ? Font.BOLD : Font.PLAIN));
        }
    }

    private JPanel crearPanelPendiente(String nombreModulo) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(TemaLogiMarket.FONDO);
        JLabel lbl = new JLabel(nombreModulo + " pendiente de integracion.", SwingConstants.CENTER);
        TemaLogiMarket.textoSecundario(lbl);
        p.add(lbl, BorderLayout.CENTER);
        return p;
    }

    private void alIniciarSesion(Usuario usuario) {
        this.usuarioActual = usuario;
        lblUsuarioSesion.setText(usuario.getNombreCompleto() + " | Rol: " + usuario.getRol().getEtiqueta());
        panelDespacho.setUsuarioActual(usuario);
        panelRastreo.limpiarResultados();

        // Se instancia PanelInventario con la instancia compartida del arbol y el permiso del rol actual
        if (panelInventario != null) {
            panelContenedorModulos.remove(panelInventario);
        }
        panelInventario = new PanelInventario(arbolProductos, usuario.esAdministrador(), tienePedidoActivo);
        panelContenedorModulos.add(panelInventario, MODULO_INVENTARIO);

        // El panel de pedidos necesita el username del vendedor autenticado, por eso se crea al iniciar sesion
        if (panelPedidos != null) {
            panelContenedorModulos.remove(panelPedidos);
        }
        panelPedidos = fabricaPanelPedidos != null
                ? fabricaPanelPedidos.apply(usuario)
                : crearPanelPendiente("Modulo de Pedidos");
        panelContenedorModulos.add(panelPedidos, MODULO_PEDIDOS);

        aplicarPermisosPorRol(usuario.getRol());
        layoutRaiz.show(panelRaiz, VISTA_SISTEMA);
    }

    private void aplicarPermisosPorRol(Rol rol) {
        boolean esAdmin = (rol == Rol.ADMINISTRADOR);
        boolean esVendedor = (rol == Rol.VENDEDOR);
        boolean esRepartidor = (rol == Rol.REPARTIDOR);

        btnInventario.setVisible(esAdmin || esVendedor);
        btnPedidos.setVisible(esAdmin || esVendedor);
        btnDespacho.setVisible(esAdmin || esRepartidor);
        btnRastreo.setVisible(true);

        if (esAdmin || esVendedor) {
            panelInventario.refrescarInventario();
            mostrarModulo(MODULO_INVENTARIO, btnInventario);
        } else {
            mostrarModulo(MODULO_DESPACHO, btnDespacho);
        }
    }

    private void cerrarSesion() {
        int respuesta = JOptionPane.showConfirmDialog(this,
                "Desea cerrar la sesion actual?",
                "Cerrar Sesion", JOptionPane.YES_NO_OPTION);

        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }

        // Se conservan las mismas estructuras en memoria entre cambios de sesion
        this.usuarioActual = null;
        panelDespacho.setUsuarioActual(null);
        panelLogin.limpiarCampos();
        layoutRaiz.show(panelRaiz, VISTA_LOGIN);
    }

    private void ejecutarCierreSeguro() {
        if (accionGuardarAlCerrar != null) {
            accionGuardarAlCerrar.run();
        }
        dispose();
        System.exit(0);
    }
}
