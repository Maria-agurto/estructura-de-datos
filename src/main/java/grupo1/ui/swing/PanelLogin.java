package grupo1.ui.swing;

import grupo1.estructuras.hash.TablaHash;
import grupo1.modelo.Usuario;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.function.Consumer;

public class PanelLogin extends JPanel {

    private final TablaHash<String, Usuario> tablaUsuarios;
    private final Consumer<Usuario> onLoginExitoso;

    private final JTextField txtUsuario;
    private final JPasswordField txtPassword;
    private final JLabel lblMensajeError;
    private final JButton btnIngresar;

    public PanelLogin(TablaHash<String, Usuario> tablaUsuarios, Consumer<Usuario> onLoginExitoso) {
        this.tablaUsuarios = tablaUsuarios;
        this.onLoginExitoso = onLoginExitoso;

        setLayout(new GridBagLayout());
        setBackground(TemaLogiMarket.FONDO);

        JPanel tarjeta = new JPanel(new GridBagLayout());
        tarjeta.setBackground(TemaLogiMarket.SUPERFICIE);
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(TemaLogiMarket.BORDE),
                BorderFactory.createEmptyBorder(32, 36, 32, 36)
        ));
        tarjeta.setPreferredSize(new Dimension(410, 350));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JLabel lblTitulo = new JLabel("LOGIMARKET", SwingConstants.CENTER);
        TemaLogiMarket.titulo(lblTitulo);
        lblTitulo.setForeground(TemaLogiMarket.PRINCIPAL);
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 4, 0);
        tarjeta.add(lblTitulo, gbc);

        JLabel lblSubtitulo = new JLabel("Sistema de Gestion Logistica", SwingConstants.CENTER);
        TemaLogiMarket.textoSecundario(lblSubtitulo);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 22, 0);
        tarjeta.add(lblSubtitulo, gbc);

        JLabel lblUsuario = new JLabel("Usuario");
        lblUsuario.setFont(lblUsuario.getFont().deriveFont(Font.BOLD));
        gbc.gridy = 2;
        gbc.insets = new Insets(4, 0, 4, 0);
        tarjeta.add(lblUsuario, gbc);

        txtUsuario = new JTextField();
        txtUsuario.setPreferredSize(new Dimension(300, 36));
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 14, 0);
        tarjeta.add(txtUsuario, gbc);

        JLabel lblPassword = new JLabel("Contrasena");
        lblPassword.setFont(lblPassword.getFont().deriveFont(Font.BOLD));
        gbc.gridy = 4;
        gbc.insets = new Insets(4, 0, 4, 0);
        tarjeta.add(lblPassword, gbc);

        txtPassword = new JPasswordField();
        txtPassword.setPreferredSize(new Dimension(300, 36));
        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 10, 0);
        tarjeta.add(txtPassword, gbc);

        lblMensajeError = new JLabel(" ", SwingConstants.CENTER);
        lblMensajeError.setForeground(TemaLogiMarket.ERROR);
        lblMensajeError.setFont(lblMensajeError.getFont().deriveFont(12f));
        gbc.gridy = 6;
        gbc.insets = new Insets(0, 0, 12, 0);
        tarjeta.add(lblMensajeError, gbc);

        btnIngresar = new JButton("Iniciar Sesion");
        TemaLogiMarket.botonPrincipal(btnIngresar);
        btnIngresar.setPreferredSize(new Dimension(300, 38));
        gbc.gridy = 7;
        gbc.insets = new Insets(0, 0, 0, 0);
        tarjeta.add(btnIngresar, gbc);

        add(tarjeta);

        btnIngresar.addActionListener(e -> autenticar());
        txtPassword.addActionListener(e -> autenticar());
        txtUsuario.addActionListener(e -> txtPassword.requestFocusInWindow());
    }

    private void autenticar() {
        String username = txtUsuario.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            lblMensajeError.setText("Ingrese usuario y contrasena.");
            return;
        }

        Usuario usuario = tablaUsuarios.buscar(username);
        if (usuario == null || !usuario.validarPassword(password)) {
            lblMensajeError.setText("Credenciales incorrectas. Acceso denegado.");
            txtPassword.setText("");
            txtPassword.requestFocusInWindow();
            return;
        }

        lblMensajeError.setText(" ");
        if (onLoginExitoso != null) {
            onLoginExitoso.accept(usuario);
        }
    }

    public void limpiarCampos() {
        txtUsuario.setText("");
        txtPassword.setText("");
        lblMensajeError.setText(" ");
        txtUsuario.requestFocusInWindow();
    }
}
