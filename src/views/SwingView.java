package views;

import controllers.MitarbeiterController;
import models.Mitarbeiter;

import javax.net.ssl.SSLServerSocket;
import javax.swing.*;
import javax.swing.event.TableModelEvent;
import javax.swing.event.TableModelListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

// Soll CRUD-Methoden und Filter darstellen
public class SwingView extends JFrame {
    private JTable tblMitarbeiter; //Anzeige der Tabelle
    private DefaultTableModel modMitarbeiter; //Daten in Tabelle
    private JComboBox<String> cbAbteilungsFilter;
    private JCheckBox chkAktivFilter;
    private JTextField txtGehaltFilter;
    private MitarbeiterController controller;
    private JPopupMenu contextmenu;

    public SwingView() {
        setupUI();
    }

    public void setController(MitarbeiterController controller) {
        this.controller = controller;
    }

    private void setupUI() {
        setTitle("Mitarbeiter Filter");
        setSize(800, 600);
        setLocationRelativeTo(null);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        contextmenu = new JPopupMenu();
        JMenuItem miLoeschen = new JMenuItem("Löschen");
        miLoeschen.addActionListener(e -> deleteMitarbeiter());
        contextmenu.add(miLoeschen);


        //North: Aktionsleiste
        setLayout(new BorderLayout(10,10));
        JPanel filterPanel = new JPanel(new FlowLayout());
        cbAbteilungsFilter = new JComboBox<>();
        cbAbteilungsFilter.addItem("Alle Abteilungen");
        chkAktivFilter = new JCheckBox("Nur aktive Mitarbeiter");
        txtGehaltFilter = new JTextField("0", 10);
        txtGehaltFilter.setHorizontalAlignment(SwingConstants.RIGHT);
        filterPanel.add(new JLabel("Abteilung"));
        filterPanel.add(cbAbteilungsFilter);
        filterPanel.add(new JLabel("Min Gehalt"));
        filterPanel.add(txtGehaltFilter);
        filterPanel.add(chkAktivFilter);
        JButton btnFiltern = new JButton("Filtern");
        filterPanel.add(btnFiltern);
        JButton btnZuruecksetzen = new JButton("Zurücksetzen");
        filterPanel.add(btnZuruecksetzen);
        add(filterPanel, BorderLayout.NORTH);

        //Center: Tabelle
        String[] coumnNames = {"Name", "Abteilung", "Gehalt", "Alter", "Aktiv"};
        modMitarbeiter = new DefaultTableModel(coumnNames, 0) {
            //<?> Platzhalter für beliebige Klasse
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                switch (columnIndex) {
                    case 2: return Double.class;
                    case 3: return Integer.class;
                    case 4: return Boolean.class;
                    default: return String.class;
                }
            }
        };

        modMitarbeiter.addTableModelListener(e -> {
            if(e.getType() == TableModelEvent.UPDATE){
                int row = e.getFirstRow();
                int column = e.getColumn();
                Object wert = modMitarbeiter.getValueAt(row, column); //geupdateter Wert
                controller.updateMitarbeiter(row, column, wert);
            }
        });

        tblMitarbeiter = new JTable(modMitarbeiter);
        tblMitarbeiter.getTableHeader().setReorderingAllowed(false);
        JScrollPane scrollPane = new JScrollPane(tblMitarbeiter);
        add(scrollPane, BorderLayout.CENTER);

        //South: Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton btnAddMitarbeiter = new JButton("Mitarbeiter hinzufügen");
        JButton btnRemoveMitarbeiter = new JButton("Mitarbeiter löschen");
        buttonPanel.add(btnAddMitarbeiter);
        buttonPanel.add(btnRemoveMitarbeiter);
        add(buttonPanel, BorderLayout.SOUTH);

        //EventListener
        //Weswegen Controller in View? damit ich nicht für
        //jedes Steuerelement public getter erstellen muss.
        //Das ist ein Kompromiss zwischen MVC und Kapselung
        btnFiltern.addActionListener(e -> filtern());
        btnZuruecksetzen.addActionListener(e -> zuruecksetzen());
        btnAddMitarbeiter.addActionListener(e -> addMitarbeiter());
        btnRemoveMitarbeiter.addActionListener(e -> deleteMitarbeiter());
        tblMitarbeiter.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseReleased(MouseEvent e) {
                if(e.isPopupTrigger()) { //ist es RMB
                    showContextMenu(e);
                }
            }

            private void showContextMenu(MouseEvent e) {
                int row = tblMitarbeiter.rowAtPoint(e.getPoint());
                if (row >= 0) {
                    tblMitarbeiter.setRowSelectionInterval(row, row);
                    contextmenu.show(tblMitarbeiter, e.getX(), e.getY());
                }
            }
        });

        setVisible(true);
    }

    private void filtern() {
        String selAbteilung = cbAbteilungsFilter.getSelectedItem().toString();
        double minGehalt = 0;
        boolean aktiv = chkAktivFilter.isSelected();
        try{
            minGehalt = Double.parseDouble(txtGehaltFilter.getText());
        }catch (NumberFormatException e){
            txtGehaltFilter.setText("0");
            JOptionPane.showMessageDialog(this, "Nur Zahlen!");
        }
        controller.filter(selAbteilung, minGehalt, aktiv);
    }
    private void zuruecksetzen() {
        cbAbteilungsFilter.setSelectedIndex(0);
        chkAktivFilter.setSelected(false);
        txtGehaltFilter.setText("0");
        controller.updateTable();
    }

    private void addMitarbeiter() {

         //modal oder nicht modal (modal = kann nicht im Elternfenster weiterarbeiten)
        JDialog dlgAdd = new JDialog(this, "Neuer Mitarbeiter", true); //true = dlgAdd.setModal(true);
        dlgAdd.setLayout(new GridLayout(0, 2, 10, 10));
        dlgAdd.getRootPane().setBorder(BorderFactory.createEmptyBorder(10, 10, 10,10));
        dlgAdd.setResizable(false);

        dlgAdd.add(new JLabel("Name"));
        JTextField txtName = new JTextField(15);
        dlgAdd.add(txtName);

        dlgAdd.add(new JLabel("Abteilung"));
        JTextField txtAbteilung = new JTextField(15);
        dlgAdd.add(txtAbteilung);

        dlgAdd.add(new JLabel("Gehalt"));
        JTextField txtGehalt = new JTextField(15);
        dlgAdd.add(txtGehalt);

        dlgAdd.add(new JLabel("Alter"));
        JTextField txtAlter = new JTextField(15);
        dlgAdd.add(txtAlter);

        dlgAdd.add(new JLabel("Aktiv"));
        JCheckBox chkAktiv = new JCheckBox();
        dlgAdd.add(chkAktiv);

        JButton btnOk = new JButton("OK");
        btnOk.addActionListener(e -> {
            try{
                String name = txtName.getText().trim();
                String abteilung = txtAbteilung.getText().trim();
                double gehalt = Double.parseDouble(txtGehalt.getText().trim());
                int alter = Integer.parseInt(txtAlter.getText().trim());
                boolean aktiv = chkAktiv.isSelected();
                if(name.isEmpty() || abteilung.isEmpty()){
                    JOptionPane.showMessageDialog(this, "Name bzw. Abteilung fehlt!");
                }
                Mitarbeiter neu = new Mitarbeiter(name, abteilung, gehalt, alter, aktiv);
                controller.addMitarbeiter(neu);
                dlgAdd.dispose();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Nur Zahlen!");
            }
        });
        dlgAdd.add(btnOk);
        JButton btnAbbrechen = new JButton("Abbrechen");
        btnAbbrechen.addActionListener(e -> dlgAdd.dispose());
        dlgAdd.add(btnAbbrechen);

        dlgAdd.pack(); //versucht Dialog in optimaler Größe darzustellen (preferredSize)
        dlgAdd.setLocationRelativeTo(this); //relativ Elternfenster
        dlgAdd.setVisible(true);
    }

    private void deleteMitarbeiter() {
        int selected = tblMitarbeiter.getSelectedRow();
        if (selected >= 0){
            int confirm = JOptionPane.showConfirmDialog(this,"Wirklich löschen?", "Bestätigung", JOptionPane.YES_NO_OPTION);
            if(confirm == JOptionPane.YES_OPTION) {
                controller.deleteMitarbeiter(selected);
            }
        } else {
            JOptionPane.showMessageDialog(this,"Mitarbeiter auswählen!");
        }
    }

    public void updateAbteilungsFilter(List<String> abteilungen) {
        cbAbteilungsFilter.removeAllItems();
        cbAbteilungsFilter.addItem("Alle Abteilungen");
        for (String abteilung : abteilungen) {
            cbAbteilungsFilter.addItem(abteilung);
        }
    }
    public void updateTable(List<Mitarbeiter> mitarbeiter) {
        modMitarbeiter.setRowCount(0);
        for (Mitarbeiter m : mitarbeiter) {
            Object[] row = {m.getName(), m.getAbteilung(), m.getGehalt(), m.getAlter(), m.isAktiv()};
            modMitarbeiter.addRow(row);
        }
    }

}
