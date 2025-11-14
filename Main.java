package vallegrade.edu.pe;

import vallegrade.edu.pe.view.FrmPrincipal;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            FrmPrincipal frm = new FrmPrincipal();
            frm.setVisible(true);
        });
    }
}