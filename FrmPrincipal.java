package vallegrade.edu.pe.view;

import javax.swing.*;
import java.awt.*;

public class FrmPrincipal extends JFrame {

    public FrmPrincipal() {
        setTitle("Sistema de Incidencias Técnicas - ValleGrade");
        setSize(420, 260);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10,10));

        JLabel titulo = new JLabel("Sistema de Incidencias Técnicas", SwingConstants.CENTER);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 16));
        add(titulo, BorderLayout.NORTH);

        JPanel p = new JPanel();
        p.setLayout(new GridLayout(3,1,8,8));
        JButton btnGestion = new JButton("Gestionar Incidencias");
        JButton btnSalir = new JButton("Salir");

        btnGestion.addActionListener(e -> {
            FrmIncidencia frm = new FrmIncidencia();
            frm.setVisible(true);
        });

        btnSalir.addActionListener(e -> System.exit(0));

        p.add(new JLabel(" "));
        p.add(btnGestion);
        p.add(btnSalir);

        add(p, BorderLayout.CENTER);
    }

    public static void main(String[] args) {
        // Look and feel opcional
        SwingUtilities.invokeLater(() -> {
            FrmPrincipal f = new FrmPrincipal();
            f.setVisible(true);
        });
    }
}