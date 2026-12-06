package views;

import dao.ApprovisionnementDAO;
import dao.FournisseurDAO;
import dao.MedicamentDAO;
import models.Approvisionnement;
import models.Fournisseur;
import models.LigneAppro;
import models.Medicament;
import models.Utilisateur;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class ApprovisionnementView extends JPanel {
    private Utilisateur utilisateurConnecte;
    private FournisseurDAO fournisseurDAO = new FournisseurDAO();
    private MedicamentDAO medicamentDAO = new MedicamentDAO();
    private ApprovisionnementDAO approDAO = new ApprovisionnementDAO();

    private JComboBox<Fournisseur> comboFournisseurs;
    private JComboBox<Medicament> comboMedicaments;
    private JSpinner spinnerQuantite;
    private JTextField txtPrixAchat;
    private JTable tableLignes;
    private DefaultTableModel modelLignes;
    private JLabel lblTotalCommande;

    private List<LigneAppro> listeLignes = new ArrayList<>();

    private final Color PRIMARY = new Color(11, 90, 73);
    private final Color PRIMARY_LIGHT = new Color(236, 253, 245);
    private final Color BG_MAIN = new Color(244, 247, 246);
    private final Color TEXT_DARK = new Color(30, 41, 59);
    private final Color BORDER_COLOR = new Color(226, 232, 240);

    public ApprovisionnementView(Utilisateur utilisateur) {
        this.utilisateurConnecte = utilisateur;
        initUI();
        chargerCombos();
    }

    private void initUI() {
        setLayout(new BorderLayout(20, 20));
        setBackground(BG_MAIN);
        setBorder(new EmptyBorder(24, 24, 24, 24));

        JPanel topCard = new JPanel();
        topCard.setBackground(Color.WHITE);
        topCard.setLayout(new BoxLayout(topCard, BoxLayout.Y_AXIS));
        topCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(3, 0, 0, 0, PRIMARY),
                new EmptyBorder(18, 20, 18, 20)
        ));

        JLabel lblTitre = new JLabel("Réception d'un Approvisionnement (Entrée en Stock)");
        lblTitre.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblTitre.setForeground(TEXT_DARK);
        lblTitre.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel rowFournisseur = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 5));
        rowFournisseur.setOpaque(false);
        rowFournisseur.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblFourn = new JLabel("Fournisseur :");
        lblFourn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        comboFournisseurs = new JComboBox<>();
        comboFournisseurs.setPreferredSize(new Dimension(320, 36));
        comboFournisseurs.setBackground(Color.WHITE);
        comboFournisseurs.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        rowFournisseur.add(lblFourn);
        rowFournisseur.add(comboFournisseurs);

        JPanel rowProduit = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 5));
        rowProduit.setOpaque(false);
        rowProduit.setAlignmentX(Component.LEFT_ALIGNMENT);

        comboMedicaments = new JComboBox<>();
        comboMedicaments.setPreferredSize(new Dimension(280, 36));
        comboMedicaments.setBackground(Color.WHITE);
        comboMedicaments.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        spinnerQuantite = new JSpinner(new SpinnerNumberModel(10, 1, 5000, 5));
        spinnerQuantite.setPreferredSize(new Dimension(80, 36));
        spinnerQuantite.setFont(new Font("Segoe UI", Font.BOLD, 13));

        txtPrixAchat = new JTextField();
        txtPrixAchat.setPreferredSize(new Dimension(110, 36));
        txtPrixAchat.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtPrixAchat.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(4, 10, 4, 10)
        ));

        JButton btnAjouterLigne = createBtn("+ Ajouter à la réception", new Color(37, 99, 235));
        btnAjouterLigne.setPreferredSize(new Dimension(200, 36));
        btnAjouterLigne.addActionListener(e -> ajouterLigne());

        rowProduit.add(new JLabel("Médicament :"));
        rowProduit.add(comboMedicaments);
        rowProduit.add(new JLabel("Qté reçue :"));
        rowProduit.add(spinnerQuantite);
        rowProduit.add(new JLabel("Prix Achat Unitaire (DH) :"));
        rowProduit.add(txtPrixAchat);
        rowProduit.add(btnAjouterLigne);

        topCard.add(lblTitre);
        topCard.add(Box.createRigidArea(new Dimension(0, 12)));
        topCard.add(rowFournisseur);
        topCard.add(Box.createRigidArea(new Dimension(0, 8)));
        topCard.add(rowProduit);

        JPanel centerCard = new JPanel(new BorderLayout(0, 15));
        centerCard.setBackground(Color.WHITE);
        centerCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                new EmptyBorder(18, 20, 18, 20)
        ));

        String[] cols = {"ID Médicament", "Médicament", "Quantité Reçue", "Prix d'Achat (DH)", "Sous-total (DH)"};
        modelLignes = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };

        tableLignes = new JTable(modelLignes);
        tableLignes.setRowHeight(32);
        tableLignes.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tableLignes.setGridColor(new Color(241, 245, 249));
        tableLignes.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tableLignes.getTableHeader().setBackground(PRIMARY_LIGHT);
        tableLignes.getTableHeader().setForeground(PRIMARY);

        JScrollPane scrollLignes = new JScrollPane(tableLignes);
        scrollLignes.getViewport().setBackground(Color.WHITE);
        scrollLignes.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));

        JPanel bottomBar = new JPanel(new BorderLayout());
        bottomBar.setOpaque(false);

        lblTotalCommande = new JLabel("Coût Total d'Approvisionnement : 0.00 DH");
        lblTotalCommande.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblTotalCommande.setForeground(PRIMARY);

        JPanel rightBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        rightBtns.setOpaque(false);

        JButton btnSupprimerLigne = createBtn("Retirer la ligne", new Color(220, 38, 38));
        btnSupprimerLigne.setPreferredSize(new Dimension(150, 40));
        btnSupprimerLigne.addActionListener(e -> retirerLigne());

        JButton btnValiderAppro = createBtn("Valider & Mettre à jour le Stock", PRIMARY);
        btnValiderAppro.setPreferredSize(new Dimension(255, 40));

        boolean isAdmin = "Admin".equalsIgnoreCase(utilisateurConnecte.getRole());
        btnValiderAppro.setEnabled(isAdmin);
        btnValiderAppro.addActionListener(e -> validerApprovisionnement());

        rightBtns.add(btnSupprimerLigne);
        rightBtns.add(btnValiderAppro);

        bottomBar.add(lblTotalCommande, BorderLayout.WEST);
        bottomBar.add(rightBtns, BorderLayout.EAST);

        centerCard.add(scrollLignes, BorderLayout.CENTER);
        centerCard.add(bottomBar, BorderLayout.SOUTH);

        add(topCard, BorderLayout.NORTH);
        add(centerCard, BorderLayout.CENTER);
    }

    private JButton createBtn(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(Color.WHITE);
        btn.setBackground(bg);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void chargerCombos() {
        comboFournisseurs.removeAllItems();
        for (Fournisseur f : fournisseurDAO.listerTous()) comboFournisseurs.addItem(f);
        comboMedicaments.removeAllItems();
        for (Medicament m : medicamentDAO.listerTous()) comboMedicaments.addItem(m);
    }

    private void ajouterLigne() {
        Medicament med = (Medicament) comboMedicaments.getSelectedItem();
        if (med == null) return;
        int qte = (int) spinnerQuantite.getValue();
        double prixAchat;
        try {
            prixAchat = Double.parseDouble(txtPrixAchat.getText().trim());
            if (prixAchat <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Veuillez saisir un prix d'achat valide (> 0).");
            return;
        }
        for (LigneAppro la : listeLignes) {
            if (la.getIdMedicament() == med.getIdMedicament()) {
                la.setQuantiteRecue(la.getQuantiteRecue() + qte);
                la.setPrixAchat(prixAchat);
                rafraichirTable();
                txtPrixAchat.setText("");
                return;
            }
        }
        listeLignes.add(new LigneAppro(0, med.getIdMedicament(), med.getNomMedicament(), qte, prixAchat));
        txtPrixAchat.setText("");
        rafraichirTable();
    }

    private void retirerLigne() {
        int row = tableLignes.getSelectedRow();
        if (row != -1) {
            listeLignes.remove(row);
            rafraichirTable();
        }
    }

    private void rafraichirTable() {
        modelLignes.setRowCount(0);
        double total = 0;
        for (LigneAppro la : listeLignes) {
            double st = la.getSousTotal();
            total += st;
            modelLignes.addRow(new Object[]{la.getIdMedicament(), la.getNomMedicament(), la.getQuantiteRecue(), String.format("%.2f", la.getPrixAchat()), String.format("%.2f", st)});
        }
        lblTotalCommande.setText(String.format("Coût Total d'Approvisionnement : %.2f DH", total));
    }

    private void validerApprovisionnement() {
        if (listeLignes.isEmpty()) return;
        Fournisseur fournisseur = (Fournisseur) comboFournisseurs.getSelectedItem();
        if (fournisseur == null) return;
        if (approDAO.enregistrerApprovisionnement(new Approvisionnement(0, null, fournisseur.getIdFournisseur()), listeLignes)) {
            JOptionPane.showMessageDialog(this, "Approvisionnement enregistré ! Le stock a été mis à jour.");
            listeLignes.clear();
            rafraichirTable();
            chargerCombos();
        }
    }
}