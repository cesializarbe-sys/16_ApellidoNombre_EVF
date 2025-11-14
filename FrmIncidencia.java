package vallegrade.edu.pe.view;

import vallegrade.edu.pe.controller.IncidenciaController;
import vallegrade.edu.pe.model.Incidencia;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class FrmIncidencia extends JFrame {

    private IncidenciaController controller;

    private JTextField txtId;
    private JComboBox<String> cbTipo;
    private JTextField txtAula;
    private JTextField txtFecha; // yyyy-MM-dd
    private JComboBox<String> cbEstado;
    private JTextArea taDescripcion;

    private JTable tabla;
    private DefaultTableModel modelo;

    private JComboBox<String> cbBuscarCampo;
    private JTextField txtBuscar;

    public FrmIncidencia() {
        controller = new IncidenciaController();
        initComponents();
        cargarTabla();
    }

    private void initComponents() {
        setTitle("Gestión de Incidencias");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8,8));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // Panel formulario
        JPanel pForm = new JPanel(new GridBagLayout());
        pForm.setBorder(BorderFactory.createTitledBorder("Formulario de incidencia"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6,6,6,6);
        c.fill = GridBagConstraints.HORIZONTAL;

        // ID oculto (solo lectura)
        txtId = new JTextField();
        txtId.setEditable(false);
        txtId.setVisible(false);

        // Tipo
        c.gridx = 0; c.gridy = 0;
        pForm.add(new JLabel("Tipo *"), c);

        cbTipo = new JComboBox<>(new String[] {"PC", "Proyector", "Conectividad", "Impresora", "Otro"});
        c.gridx = 1; c.gridy = 0;
        pForm.add(cbTipo, c);

        // Aula
        c.gridx = 0; c.gridy = 1;
        pForm.add(new JLabel("Aula *"), c);
        txtAula = new JTextField();
        c.gridx = 1; c.gridy = 1;
        pForm.add(txtAula, c);

        // Fecha
        c.gridx = 0; c.gridy = 2;
        pForm.add(new JLabel("Fecha (yyyy-MM-dd) *"), c);
        txtFecha = new JTextField();
        txtFecha.setToolTipText("Formato: yyyy-MM-dd (ej: 2025-11-14)");
        c.gridx = 1; c.gridy = 2;
        pForm.add(txtFecha, c);

        // Estado
        c.gridx = 0; c.gridy = 3;
        pForm.add(new JLabel("Estado *"), c);
        cbEstado = new JComboBox<>(new String[] {"Pendiente", "Procesando", "Resuelto"});
        c.gridx = 1; c.gridy = 3;
        pForm.add(cbEstado, c);

        // Descripción
        c.gridx = 0; c.gridy = 4;
        pForm.add(new JLabel("Descripción *"), c);
        taDescripcion = new JTextArea(4, 20);
        JScrollPane spDesc = new JScrollPane(taDescripcion);
        c.gridx = 1; c.gridy = 4;
        pForm.add(spDesc, c);

        // Botones
        JPanel pBot = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton btnRegistrar = new JButton("Registrar");
        JButton btnModificar = new JButton("Modificar");
        JButton btnEliminar = new JButton("Eliminar");
        JButton btnLimpiar = new JButton("Limpiar");

        pBot.add(btnRegistrar);
        pBot.add(btnModificar);
        pBot.add(btnEliminar);
        pBot.add(btnLimpiar);

        c.gridx = 0; c.gridy = 5; c.gridwidth = 2;
        pForm.add(pBot, c);

        // Panel búsqueda y reporte
        JPanel pBuscar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        pBuscar.setBorder(BorderFactory.createTitledBorder("Buscar / Reporte"));
        cbBuscarCampo = new JComboBox<>(new String[] {"tipo", "aula", "estado"});
        txtBuscar = new JTextField(18);
        JButton btnBuscar = new JButton("Buscar");
        JButton btnMostrarTodos = new JButton("Mostrar Todos");
        JButton btnReportePendientes = new JButton("Reporte: Pendientes");

        pBuscar.add(new JLabel("Campo"));
        pBuscar.add(cbBuscarCampo);
        pBuscar.add(new JLabel("Valor"));
        pBuscar.add(txtBuscar);
        pBuscar.add(btnBuscar);
        pBuscar.add(btnMostrarTodos);
        pBuscar.add(btnReportePendientes);

        // Tabla
        modelo = new DefaultTableModel(new String[] {"ID","Tipo","Aula","Fecha","Estado","Descripción"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tabla = new JTable(modelo);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane spTabla = new JScrollPane(tabla);

        // Agregar a la ventana
        add(pForm, BorderLayout.WEST);
        add(pBuscar, BorderLayout.NORTH);
        add(spTabla, BorderLayout.CENTER);

        // Listeners
        btnRegistrar.addActionListener(e -> registrar());
        btnModificar.addActionListener(e -> modificar());
        btnEliminar.addActionListener(e -> eliminar());
        btnLimpiar.addActionListener(e -> limpiarFormulario());
        btnBuscar.addActionListener(e -> buscar());
        btnMostrarTodos.addActionListener(e -> cargarTabla());
        btnReportePendientes.addActionListener(e -> reportePendientes());

        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                llenarFormularioDesdeTabla();
            }
        });
    }

    private void cargarTabla() {
        List<Incidencia> lista = controller.listar();
        actualizarTabla(lista);
    }

    private void actualizarTabla(List<Incidencia> lista) {
        modelo.setRowCount(0);
        for (Incidencia i : lista) {
            modelo.addRow(new Object[] {
                    i.getId(),
                    i.getTipo(),
                    i.getAula(),
                    i.getFecha(),
                    i.getEstado(),
                    i.getDescripcion()
            });
        }
    }

    private void registrar() {
        if (!validarCampos()) return;
        String tipo = cbTipo.getSelectedItem().toString();
        String aula = txtAula.getText().trim();
        String fecha = txtFecha.getText().trim();
        String estado = cbEstado.getSelectedItem().toString();
        String descripcion = taDescripcion.getText().trim();

        boolean ok = controller.registrar(tipo, aula, fecha, estado, descripcion);
        if (ok) {
            JOptionPane.showMessageDialog(this, "Incidencia registrada.");
            limpiarFormulario();
            cargarTabla();
        } else {
            JOptionPane.showMessageDialog(this, "No se pudo registrar. Revisa la consola.");
        }
    }

    private void modificar() {
        if (txtId.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Selecciona una incidencia de la tabla para modificar.");
            return;
        }
        if (!validarCampos()) return;

        int id = Integer.parseInt(txtId.getText());
        String tipo = cbTipo.getSelectedItem().toString();
        String aula = txtAula.getText().trim();
        String fecha = txtFecha.getText().trim();
        String estado = cbEstado.getSelectedItem().toString();
        String descripcion = taDescripcion.getText().trim();

        boolean ok = controller.modificar(id, tipo, aula, fecha, estado, descripcion);
        if (ok) {
            JOptionPane.showMessageDialog(this, "Incidencia modificada.");
            limpiarFormulario();
            cargarTabla();
        } else {
            JOptionPane.showMessageDialog(this, "No se pudo modificar. Revisa la consola.");
        }
    }

    private void eliminar() {
        if (txtId.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Selecciona una incidencia de la tabla para eliminar.");
            return;
        }
        int id = Integer.parseInt(txtId.getText());
        int confirm = JOptionPane.showConfirmDialog(this, "¿Eliminar incidencia ID " + id + "?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            boolean ok = controller.eliminar(id);
            if (ok) {
                JOptionPane.showMessageDialog(this, "Incidencia eliminada.");
                limpiarFormulario();
                cargarTabla();
            } else {
                JOptionPane.showMessageDialog(this, "No se pudo eliminar. Revisa la consola.");
            }
        }
    }

    private void buscar() {
        String campo = cbBuscarCampo.getSelectedItem().toString();
        String valor = txtBuscar.getText().trim();
        if (valor.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese un valor para buscar.");
            return;
        }
        List<Incidencia> lista = controller.buscar(campo, valor);
        actualizarTabla(lista);
    }

    private void reportePendientes() {
        List<Incidencia> lista = controller.listarPendientes();
        // mostrar en la misma tabla (JTable filtrada como reporte)
        actualizarTabla(lista);
        JOptionPane.showMessageDialog(this, "Mostrando reporte: Incidencias Pendientes (" + lista.size() + ")");
    }

    private void llenarFormularioDesdeTabla() {
        int fila = tabla.getSelectedRow();
        if (fila >= 0) {
            txtId.setText(modelo.getValueAt(fila, 0).toString());
            cbTipo.setSelectedItem(modelo.getValueAt(fila, 1).toString());
            txtAula.setText(modelo.getValueAt(fila, 2).toString());
            txtFecha.setText(modelo.getValueAt(fila, 3).toString());
            cbEstado.setSelectedItem(modelo.getValueAt(fila, 4).toString());
            taDescripcion.setText(modelo.getValueAt(fila, 5).toString());
        }
    }

    private void limpiarFormulario() {
        txtId.setText("");
        cbTipo.setSelectedIndex(0);
        txtAula.setText("");
        txtFecha.setText("");
        cbEstado.setSelectedIndex(0);
        taDescripcion.setText("");
        tabla.clearSelection();
    }

    private boolean validarCampos() {
        String aula = txtAula.getText().trim();
        String fecha = txtFecha.getText().trim();
        String descripcion = taDescripcion.getText().trim();

        if (aula.isEmpty() || fecha.isEmpty() || descripcion.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Complete los campos obligatorios (*)");
            return false;
        }
        // validar formato fecha yyyy-MM-dd
        if (!fecha.matches("\\d{4}-\\d{2}-\\d{2}")) {
            JOptionPane.showMessageDialog(this, "Fecha inválida. Use formato yyyy-MM-dd (ej: 2025-11-14)");
            return false;
        }
        try {
            java.sql.Date.valueOf(fecha); // validación simple
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Fecha inválida. Revise el valor.");
            return false;
        }
        return true;
    }
}