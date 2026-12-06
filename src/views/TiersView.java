package views;

import dao.ClientDAO;
import dao.FournisseurDAO;
import models.Client;
import models.Fournisseur;
import models.Utilisateur;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class TiersView extends JPanel {
    private Utilisateur utilisateur;
    private ClientDAO clientDAO = new ClientDAO();
    private FournisseurDAO fournisseurDAO = new FournisseurDAO();

    // Clients
    private JTable tableClients;
    private DefaultTableModel modelClients;
    private JTextField txtRechClient, txtNomClient, txtTelClient, txtAdrClient;
    private int selectedClientId = -1;

    // Fournisseurs
    private JTable tableFourn;
    private DefaultTableModel modelFourn;
    private JTextField txtRechFourn, txtNomFourn, txtTelFourn, txtAdrFourn, txtEmailFourn;
    private int selectedFournId = -1;

    private final Color PRIMARY = new Color(11, 90, 73);
    private final Color PRIMARY_LIGHT = new Color(236, 253, 245);
    private final Color BG_MAIN = new Color(244, 247, 246);
    private final Color TEXT_DARK = new Color(30, 41, 59);
    private final Color BORDER_COLOR = new Color(226, 232, 240);

    public TiersView(Utilisateur utilisateur) {
        this.utilisateur = utilisateur;
        initUI();
        chargerClients("");
        chargerFournisseurs("");
    }

    private void initUI() {
        setLayout(new BorderLayout());
        setBackground(BG_MAIN);
        setBorder(new EmptyBorder(20, 24, 24, 24));

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tabs.setBackground(Color.WHITE);
        tabs.setForeground(TEXT_DARK);
        tabs.addTab("   Répertoire Clients   ", creerPanelClients());
        tabs.addTab("   Répertoire Fournisseurs   ", creerPanelFournisseurs());

        add(tabs, BorderLayout.CENTER);
    }

    // ================= ONGLET 1 : CLIENTS =================
    private JPanel creerPanelClients() {
        JPanel panel = new JPanel(new BorderLayout(22, 20));
        panel.setBackground(BG_MAIN);
        panel.setBorder(new EmptyBorder(16, 0, 0, 0));

        JPanel leftCard = createCardPanel(PRIMARY);
        leftCard.setLayout(new BorderLayout(0, 14));

        // Header + Recherche Client
        JPanel headerLeft = new JPanel();
        headerLeft.setLayout(new BoxLayout(headerLeft, BoxLayout.Y_AXIS));
        headerLeft.setOpaque(false);

        JLabel lblTitre = new JLabel("Liste des Clients Enregistrés");
        lblTitre.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblTitre.setForeground(TEXT_DARK);
        lblTitre.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel searchRow = new JPanel(new BorderLayout(10, 0));
        searchRow.setOpaque(false);
        searchRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        searchRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSearch = new JLabel("Filtrer par nom :");
        lblSearch.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblSearch.setForeground(new Color(100, 116, 139));

        txtRechClient = new JTextField();
        txtRechClient.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtRechClient.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(6, 12, 6, 12)
        ));
        txtRechClient.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                chargerClients(txtRechClient.getText().trim().toLowerCase());
            }
        });

        searchRow.add(lblSearch, BorderLayout.WEST);
        searchRow.add(txtRechClient, BorderLayout.CENTER);

        headerLeft.add(lblTitre);
        headerLeft.add(Box.createRigidArea(new Dimension(0, 10)));
        headerLeft.add(searchRow);

        modelClients = new DefaultTableModel(new String[]{"ID", "Nom Complet", "Téléphone", "Adresse"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tableClients = new JTable(modelClients);
        styleTable(tableClients);
        tableClients.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tableClients.getSelectedRow() != -1) {
                int r = tableClients.getSelectedRow();
                selectedClientId = Integer.parseInt(modelClients.getValueAt(r, 0).toString());
                txtNomClient.setText(modelClients.getValueAt(r, 1).toString());
                txtTelClient.setText(modelClients.getValueAt(r, 2) != null ? modelClients.getValueAt(r, 2).toString() : "");
                txtAdrClient.setText(modelClients.getValueAt(r, 3) != null ? modelClients.getValueAt(r, 3).toString() : "");
            }
        });

        JScrollPane scroll = new JScrollPane(tableClients);
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));

        leftCard.add(headerLeft, BorderLayout.NORTH);
        leftCard.add(scroll, BorderLayout.CENTER);

        // Formulaire Droit Client
        JPanel rightCard = createCardPanel(new Color(37, 99, 235));
        rightCard.setPreferredSize(new Dimension(345, 0));
        rightCard.setLayout(new BoxLayout(rightCard, BoxLayout.Y_AXIS));

        JLabel lblForm = new JLabel("Fiche Détails Client");
        lblForm.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblForm.setForeground(TEXT_DARK);
        lblForm.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtNomClient = createField();
        txtTelClient = createField();
        txtAdrClient = createField();

        rightCard.add(lblForm);
        rightCard.add(Box.createRigidArea(new Dimension(0, 16)));
        addRow(rightCard, "Nom complet du client *", txtNomClient);
        addRow(rightCard, "Numéro de téléphone", txtTelClient);
        addRow(rightCard, "Adresse / Quartier", txtAdrClient);
        rightCard.add(Box.createRigidArea(new Dimension(0, 16)));

        JPanel btns = new JPanel(new GridLayout(2, 2, 10, 10));
        btns.setOpaque(false);
        btns.setMaximumSize(new Dimension(Integer.MAX_VALUE, 82));
        btns.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnAdd = createBtn("Ajouter", PRIMARY);
        JButton btnUpd = createBtn("Modifier", new Color(37, 99, 235));
        JButton btnDel = createBtn("Supprimer", new Color(220, 38, 38));
        JButton btnClr = createBtn("Nouveau / Vider", new Color(100, 116, 139));

        btnAdd.addActionListener(e -> {
            if (txtNomClient.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Le nom du client est obligatoire.");
                return;
            }
            if (clientDAO.ajouter(new Client(0, txtNomClient.getText().trim(), txtTelClient.getText().trim(), txtAdrClient.getText().trim()))) {
                viderClient();
                chargerClients("");
            }
        });
        btnUpd.addActionListener(e -> {
            if (selectedClientId == -1) return;
            if (clientDAO.modifier(new Client(selectedClientId, txtNomClient.getText().trim(), txtTelClient.getText().trim(), txtAdrClient.getText().trim()))) {
                viderClient();
                chargerClients("");
            }
        });
        btnDel.addActionListener(e -> {
            if (selectedClientId == -1) return;
            if (clientDAO.supprimer(selectedClientId)) {
                viderClient();
                chargerClients("");
            } else {
                JOptionPane.showMessageDialog(this, "Impossible : client lié à des ventes existantes.", "Contrainte", JOptionPane.ERROR_MESSAGE);
            }
        });
        btnClr.addActionListener(e -> viderClient());

        btns.add(btnAdd); btns.add(btnUpd); btns.add(btnDel); btns.add(btnClr);
        rightCard.add(btns);

        panel.add(leftCard, BorderLayout.CENTER);
        panel.add(rightCard, BorderLayout.EAST);
        return panel;
    }

    // ================= ONGLET 2 : FOURNISSEURS =================
    private JPanel creerPanelFournisseurs() {
        JPanel panel = new JPanel(new BorderLayout(22, 20));
        panel.setBackground(BG_MAIN);
        panel.setBorder(new EmptyBorder(16, 0, 0, 0));

        JPanel leftCard = createCardPanel(PRIMARY);
        leftCard.setLayout(new BorderLayout(0, 14));

        // Header + Recherche Fournisseur
        JPanel headerLeft = new JPanel();
        headerLeft.setLayout(new BoxLayout(headerLeft, BoxLayout.Y_AXIS));
        headerLeft.setOpaque(false);

        JLabel lblTitre = new JLabel("Liste des Fournisseurs & Laboratoires");
        lblTitre.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblTitre.setForeground(TEXT_DARK);
        lblTitre.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel searchRow = new JPanel(new BorderLayout(10, 0));
        searchRow.setOpaque(false);
        searchRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        searchRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSearch = new JLabel("Filtrer par société :");
        lblSearch.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblSearch.setForeground(new Color(100, 116, 139));

        txtRechFourn = new JTextField();
        txtRechFourn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtRechFourn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(6, 12, 6, 12)
        ));
        txtRechFourn.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                chargerFournisseurs(txtRechFourn.getText().trim().toLowerCase());
            }
        });

        searchRow.add(lblSearch, BorderLayout.WEST);
        searchRow.add(txtRechFourn, BorderLayout.CENTER);

        headerLeft.add(lblTitre);
        headerLeft.add(Box.createRigidArea(new Dimension(0, 10)));
        headerLeft.add(searchRow);

        modelFourn = new DefaultTableModel(new String[]{"ID", "Société / Fournisseur", "Téléphone", "Adresse", "Email"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tableFourn = new JTable(modelFourn);
        styleTable(tableFourn);
        tableFourn.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tableFourn.getSelectedRow() != -1) {
                int r = tableFourn.getSelectedRow();
                selectedFournId = Integer.parseInt(modelFourn.getValueAt(r, 0).toString());
                txtNomFourn.setText(modelFourn.getValueAt(r, 1).toString());
                txtTelFourn.setText(modelFourn.getValueAt(r, 2) != null ? modelFourn.getValueAt(r, 2).toString() : "");
                txtAdrFourn.setText(modelFourn.getValueAt(r, 3) != null ? modelFourn.getValueAt(r, 3).toString() : "");
                txtEmailFourn.setText(modelFourn.getValueAt(r, 4) != null ? modelFourn.getValueAt(r, 4).toString() : "");
            }
        });

        JScrollPane scroll = new JScrollPane(tableFourn);
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));

        leftCard.add(headerLeft, BorderLayout.NORTH);
        leftCard.add(scroll, BorderLayout.CENTER);

        // Formulaire Droit Fournisseur
        JPanel rightCard = createCardPanel(new Color(37, 99, 235));
        rightCard.setPreferredSize(new Dimension(345, 0));
        rightCard.setLayout(new BoxLayout(rightCard, BoxLayout.Y_AXIS));

        JLabel lblForm = new JLabel("Fiche Détails Fournisseur");
        lblForm.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblForm.setForeground(TEXT_DARK);
        lblForm.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtNomFourn = createField();
        txtTelFourn = createField();
        txtAdrFourn = createField();
        txtEmailFourn = createField();

        rightCard.add(lblForm);
        rightCard.add(Box.createRigidArea(new Dimension(0, 16)));
        addRow(rightCard, "Nom du fournisseur *", txtNomFourn);
        addRow(rightCard, "Numéro de téléphone", txtTelFourn);
        addRow(rightCard, "Adresse / Ville", txtAdrFourn);
        addRow(rightCard, "Email professionnel", txtEmailFourn);
        rightCard.add(Box.createRigidArea(new Dimension(0, 16)));

        JPanel btns = new JPanel(new GridLayout(2, 2, 10, 10));
        btns.setOpaque(false);
        btns.setMaximumSize(new Dimension(Integer.MAX_VALUE, 82));
        btns.setAlignmentX(Component.LEFT_ALIGNMENT);

        boolean isAdmin = "Admin".equalsIgnoreCase(utilisateur.getRole());
        JButton btnAdd = createBtn("Ajouter", PRIMARY);
        JButton btnUpd = createBtn("Modifier", new Color(37, 99, 235));
        JButton btnDel = createBtn("Supprimer", new Color(220, 38, 38));
        JButton btnClr = createBtn("Nouveau / Vider", new Color(100, 116, 139));

        btnAdd.setEnabled(isAdmin);
        btnUpd.setEnabled(isAdmin);
        btnDel.setEnabled(isAdmin);

        btnAdd.addActionListener(e -> {
            if (txtNomFourn.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Le nom du fournisseur est obligatoire.");
                return;
            }
            if (fournisseurDAO.ajouter(new Fournisseur(0, txtNomFourn.getText().trim(), txtTelFourn.getText().trim(), txtAdrFourn.getText().trim(), txtEmailFourn.getText().trim()))) {
                viderFourn();
                chargerFournisseurs("");
            }
        });
        btnUpd.addActionListener(e -> {
            if (selectedFournId == -1) return;
            if (fournisseurDAO.modifier(new Fournisseur(selectedFournId, txtNomFourn.getText().trim(), txtTelFourn.getText().trim(), txtAdrFourn.getText().trim(), txtEmailFourn.getText().trim()))) {
                viderFourn();
                chargerFournisseurs("");
            }
        });
        btnDel.addActionListener(e -> {
            if (selectedFournId == -1) return;
            if (fournisseurDAO.supprimer(selectedFournId)) {
                viderFourn();
                chargerFournisseurs("");
            } else {
                JOptionPane.showMessageDialog(this, "Impossible : fournisseur lié à des approvisionnements.", "Contrainte", JOptionPane.ERROR_MESSAGE);
            }
        });
        btnClr.addActionListener(e -> viderFourn());

        btns.add(btnAdd); btns.add(btnUpd); btns.add(btnDel); btns.add(btnClr);
        rightCard.add(btns);

        panel.add(leftCard, BorderLayout.CENTER);
        panel.add(rightCard, BorderLayout.EAST);
        return panel;
    }

    private void chargerClients(String filtre) {
        modelClients.setRowCount(0);
        for (Client c : clientDAO.listerTous()) {
            if (filtre.isEmpty() || c.getNomClient().toLowerCase().contains(filtre)) {
                modelClients.addRow(new Object[]{c.getIdClient(), c.getNomClient(), c.getTelephone(), c.getAdresse()});
            }
        }
    }

    private void chargerFournisseurs(String filtre) {
        modelFourn.setRowCount(0);
        for (Fournisseur f : fournisseurDAO.listerTous()) {
            if (filtre.isEmpty() || f.getNomFournisseur().toLowerCase().contains(filtre)) {
                modelFourn.addRow(new Object[]{f.getIdFournisseur(), f.getNomFournisseur(), f.getTelephone(), f.getAdresse(), f.getEmail()});
            }
        }
    }

    private void viderClient() {
        selectedClientId = -1;
        txtNomClient.setText(""); txtTelClient.setText(""); txtAdrClient.setText("");
        tableClients.clearSelection();
    }

    private void viderFourn() {
        selectedFournId = -1;
        txtNomFourn.setText(""); txtTelFourn.setText(""); txtAdrFourn.setText(""); txtEmailFourn.setText("");
        tableFourn.clearSelection();
    }

    private JPanel createCardPanel(Color topAccent) {
        JPanel p = new JPanel();
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(3, 0, 0, 0, topAccent),
                new EmptyBorder(18, 20, 18, 20)
        ));
        return p;
    }

    private JTextField createField() {
        JTextField f = new JTextField();
        f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
        f.setAlignmentX(Component.LEFT_ALIGNMENT);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(4, 10, 4, 10)
        ));
        return f;
    }

    private void addRow(JPanel c, String label, JTextField f) {
        JLabel l = new JLabel(label);
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        l.setForeground(TEXT_DARK);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        c.add(l);
        c.add(Box.createRigidArea(new Dimension(0, 4)));
        c.add(f);
        c.add(Box.createRigidArea(new Dimension(0, 11)));
    }

    private JButton createBtn(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setForeground(Color.WHITE);
        b.setBackground(bg);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return b;
    }

    private void styleTable(JTable t) {
        t.setRowHeight(32);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        t.setGridColor(new Color(241, 245, 249));
        t.setSelectionBackground(PRIMARY_LIGHT);
        t.setSelectionForeground(PRIMARY);
        t.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        t.getTableHeader().setBackground(PRIMARY_LIGHT);
        t.getTableHeader().setForeground(PRIMARY);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    }
}