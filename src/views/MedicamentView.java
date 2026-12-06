package views;

import dao.MedicamentDAO;
import models.Medicament;
import models.Utilisateur;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.sql.Date;
import java.util.List;

public class MedicamentView extends JPanel {
    private MedicamentDAO medicamentDAO = new MedicamentDAO();
    private Utilisateur utilisateur;
    private JTable table;
    private DefaultTableModel tableModel;

    private JTextField txtRecherche, txtNom, txtPrix, txtStock, txtDateExp, txtSeuil;
    private JTextArea txtDescription;
    private int selectedId = -1;

    private final Color PRIMARY = new Color(11, 90, 73);
    private final Color PRIMARY_LIGHT = new Color(236, 253, 245);
    private final Color BG_MAIN = new Color(244, 247, 246);
    private final Color TEXT_DARK = new Color(30, 41, 59);
    private final Color BORDER_COLOR = new Color(226, 232, 240);

    public MedicamentView(Utilisateur utilisateur) {
        this.utilisateur = utilisateur;
        initUI();
        chargerDonnees(medicamentDAO.listerTous());
    }

    private void initUI() {
        setLayout(new BorderLayout(22, 20));
        setBackground(BG_MAIN);
        setBorder(new EmptyBorder(24, 24, 24, 24));

        // ================= PANNEAU GAUCHE : LISTE & RECHERCHE =================
        JPanel leftCard = new JPanel(new BorderLayout(0, 14));
        leftCard.setBackground(Color.WHITE);
        leftCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(3, 0, 0, 0, PRIMARY),
                new EmptyBorder(18, 20, 18, 20)
        ));

        JPanel headerLeft = new JPanel();
        headerLeft.setLayout(new BoxLayout(headerLeft, BoxLayout.Y_AXIS));
        headerLeft.setOpaque(false);

        JLabel lblTitre = new JLabel("Catalogue des Médicaments & Inventaire");
        lblTitre.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblTitre.setForeground(TEXT_DARK);
        lblTitre.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel searchRow = new JPanel(new BorderLayout(10, 0));
        searchRow.setOpaque(false);
        searchRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        searchRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSearch = new JLabel("Rechercher un produit :");
        lblSearch.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblSearch.setForeground(new Color(100, 116, 139));

        txtRecherche = new JTextField();
        txtRecherche.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtRecherche.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(6, 12, 6, 12)
        ));
        txtRecherche.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                String mot = txtRecherche.getText().trim();
                chargerDonnees(mot.isEmpty() ? medicamentDAO.listerTous() : medicamentDAO.rechercherParNom(mot));
            }
        });

        searchRow.add(lblSearch, BorderLayout.WEST);
        searchRow.add(txtRecherche, BorderLayout.CENTER);

        headerLeft.add(lblTitre);
        headerLeft.add(Box.createRigidArea(new Dimension(0, 12)));
        headerLeft.add(searchRow);

        // Table JTable
        String[] cols = {"ID", "Nom", "Description", "Prix (DH)", "Stock", "Seuil", "Expiration"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        table = new JTable(tableModel);
        table.setRowHeight(32);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setGridColor(new Color(241, 245, 249));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBackground(PRIMARY_LIGHT);
        table.getTableHeader().setForeground(PRIMARY);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean isSel, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, val, isSel, hasFocus, row, col);
                int stock = Integer.parseInt(t.getValueAt(row, 4).toString());
                int seuil = Integer.parseInt(t.getValueAt(row, 5).toString());

                if (!isSel) {
                    if (stock <= seuil) {
                        c.setBackground(new Color(254, 226, 226));
                        c.setForeground(new Color(153, 27, 27));
                    } else {
                        c.setBackground(Color.WHITE);
                        c.setForeground(TEXT_DARK);
                    }
                }
                return c;
            }
        });

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                remplirFormulaireDepuisTable();
            }
        });

        JScrollPane scrollTable = new JScrollPane(table);
        scrollTable.getViewport().setBackground(Color.WHITE);
        scrollTable.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));

        leftCard.add(headerLeft, BorderLayout.NORTH);
        leftCard.add(scrollTable, BorderLayout.CENTER);

        // ================= PANNEAU DROIT : FORMULAIRE CRUD =================
        JPanel rightCard = new JPanel();
        rightCard.setBackground(Color.WHITE);
        rightCard.setPreferredSize(new Dimension(350, 0));
        rightCard.setLayout(new BoxLayout(rightCard, BoxLayout.Y_AXIS));
        rightCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(3, 0, 0, 0, new Color(37, 99, 235)),
                new EmptyBorder(18, 20, 18, 20)
        ));

        JLabel lblFormTitre = new JLabel("Fiche Détails Médicament");
        lblFormTitre.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblFormTitre.setForeground(TEXT_DARK);
        lblFormTitre.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtNom = createField();
        txtPrix = createField();
        txtStock = createField();
        txtSeuil = createField();
        txtDateExp = createField();

        txtDescription = new JTextArea(3, 20);
        txtDescription.setLineWrap(true);
        txtDescription.setWrapStyleWord(true);
        txtDescription.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        JScrollPane scrollDesc = new JScrollPane(txtDescription);
        scrollDesc.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
        scrollDesc.setMaximumSize(new Dimension(Integer.MAX_VALUE, 65));
        scrollDesc.setAlignmentX(Component.LEFT_ALIGNMENT);

        rightCard.add(lblFormTitre);
        rightCard.add(Box.createRigidArea(new Dimension(0, 15)));
        addFormRow(rightCard, "Nom du médicament *", txtNom);
        addFormRow(rightCard, "Prix Unitaire (DH) *", txtPrix);
        addFormRow(rightCard, "Quantité en Stock *", txtStock);
        addFormRow(rightCard, "Seuil Minimal d'Alerte *", txtSeuil);
        addFormRow(rightCard, "Date Expiration (AAAA-MM-JJ) *", txtDateExp);

        JLabel lblDesc = new JLabel("Description / Posologie");
        lblDesc.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblDesc.setForeground(TEXT_DARK);
        lblDesc.setAlignmentX(Component.LEFT_ALIGNMENT);
        rightCard.add(lblDesc);
        rightCard.add(Box.createRigidArea(new Dimension(0, 4)));
        rightCard.add(scrollDesc);
        rightCard.add(Box.createRigidArea(new Dimension(0, 18)));

        JPanel btnGrid = new JPanel(new GridLayout(2, 2, 10, 10));
        btnGrid.setOpaque(false);
        btnGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 82));
        btnGrid.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnAjouter = createActionBtn("Ajouter", PRIMARY);
        JButton btnModifier = createActionBtn("Modifier", new Color(37, 99, 235));
        JButton btnSupprimer = createActionBtn("Supprimer", new Color(220, 38, 38));
        JButton btnVider = createActionBtn("Nouveau / Vider", new Color(100, 116, 139));

        boolean isAdmin = "Admin".equalsIgnoreCase(utilisateur.getRole());
        btnAjouter.setEnabled(isAdmin);
        btnModifier.setEnabled(isAdmin);
        btnSupprimer.setEnabled(isAdmin);

        btnAjouter.addActionListener(e -> ajouterMedicament());
        btnModifier.addActionListener(e -> modifierMedicament());
        btnSupprimer.addActionListener(e -> supprimerMedicament());
        btnVider.addActionListener(e -> viderFormulaire());

        btnGrid.add(btnAjouter);
        btnGrid.add(btnModifier);
        btnGrid.add(btnSupprimer);
        btnGrid.add(btnVider);

        rightCard.add(btnGrid);

        add(leftCard, BorderLayout.CENTER);
        add(rightCard, BorderLayout.EAST);
    }

    private JTextField createField() {
        JTextField f = new JTextField();
        f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        f.setAlignmentX(Component.LEFT_ALIGNMENT);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(4, 10, 4, 10)
        ));
        return f;
    }

    private void addFormRow(JPanel container, String label, JTextField field) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(TEXT_DARK);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        container.add(lbl);
        container.add(Box.createRigidArea(new Dimension(0, 4)));
        container.add(field);
        container.add(Box.createRigidArea(new Dimension(0, 10)));
    }

    private JButton createActionBtn(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setForeground(Color.WHITE);
        btn.setBackground(bg);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void chargerDonnees(List<Medicament> liste) {
        tableModel.setRowCount(0);
        for (Medicament m : liste) {
            tableModel.addRow(new Object[]{
                    m.getIdMedicament(),
                    m.getNomMedicament(),
                    m.getDescription(),
                    m.getPrixUnitaire(),
                    m.getQuantiteStock(),
                    m.getSeuilMinimal(),
                    m.getDateExpiration()
            });
        }
    }

    private void remplirFormulaireDepuisTable() {
        int row = table.getSelectedRow();
        selectedId = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
        txtNom.setText(tableModel.getValueAt(row, 1).toString());
        txtDescription.setText(tableModel.getValueAt(row, 2) != null ? tableModel.getValueAt(row, 2).toString() : "");
        txtPrix.setText(tableModel.getValueAt(row, 3).toString());
        txtStock.setText(tableModel.getValueAt(row, 4).toString());
        txtSeuil.setText(tableModel.getValueAt(row, 5).toString());
        txtDateExp.setText(tableModel.getValueAt(row, 6).toString());
    }

    private void viderFormulaire() {
        selectedId = -1;
        txtNom.setText(""); txtDescription.setText(""); txtPrix.setText("");
        txtStock.setText(""); txtSeuil.setText(""); txtDateExp.setText("");
        table.clearSelection();
    }

    private Medicament lireFormulaire() throws Exception {
        String nom = txtNom.getText().trim();
        if (nom.isEmpty()) throw new Exception("Le nom du médicament est obligatoire.");
        double prix = Double.parseDouble(txtPrix.getText().trim());
        int stock = Integer.parseInt(txtStock.getText().trim());
        int seuil = Integer.parseInt(txtSeuil.getText().trim());
        Date dateExp = Date.valueOf(txtDateExp.getText().trim());
        return new Medicament(selectedId, nom, txtDescription.getText().trim(), prix, stock, dateExp, seuil);
    }

    private void ajouterMedicament() {
        try {
            if (medicamentDAO.ajouter(lireFormulaire())) {
                JOptionPane.showMessageDialog(this, "Médicament ajouté avec succès !");
                viderFormulaire();
                chargerDonnees(medicamentDAO.listerTous());
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Vérifiez les valeurs saisies (Date : AAAA-MM-JJ).", "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void modifierMedicament() {
        if (selectedId == -1) return;
        try {
            if (medicamentDAO.modifier(lireFormulaire())) {
                JOptionPane.showMessageDialog(this, "Médicament modifié !");
                viderFormulaire();
                chargerDonnees(medicamentDAO.listerTous());
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erreur : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void supprimerMedicament() {
        if (selectedId == -1) return;
        int confirm = JOptionPane.showConfirmDialog(this, "Supprimer ce médicament ?", "Confirmation", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (medicamentDAO.supprimer(selectedId)) {
                viderFormulaire();
                chargerDonnees(medicamentDAO.listerTous());
            } else {
                JOptionPane.showMessageDialog(this, "Impossible : médicament déjà lié à des ventes.", "Contrainte", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}