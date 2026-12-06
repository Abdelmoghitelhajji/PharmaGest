package views;

import dao.ClientDAO;
import dao.MedicamentDAO;
import dao.VenteDAO;
import models.Client;
import models.LigneVente;
import models.Medicament;
import models.Utilisateur;
import models.Vente;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class VenteView extends JPanel {
    private Utilisateur utilisateurConnecte;
    private MedicamentDAO medicamentDAO = new MedicamentDAO();
    private ClientDAO clientDAO = new ClientDAO();
    private VenteDAO venteDAO = new VenteDAO();

    private JTable tableMedicaments, tablePanier;
    private DefaultTableModel modelMedicaments, modelPanier;
    private JTextField txtRecherche;
    private JSpinner spinnerQuantite;
    private JComboBox<Client> comboClients;
    private JLabel lblTotal;

    private List<Medicament> listeMedicamentsActuelle;
    private List<LigneVente> panier = new ArrayList<>();

    private final Color PRIMARY = new Color(11, 90, 73);
    private final Color PRIMARY_LIGHT = new Color(236, 253, 245);
    private final Color BG_MAIN = new Color(244, 247, 246);
    private final Color TEXT_DARK = new Color(30, 41, 59);
    private final Color BORDER_COLOR = new Color(226, 232, 240);

    public VenteView(Utilisateur utilisateur) {
        this.utilisateurConnecte = utilisateur;
        initUI();
        chargerMedicaments("");
        chargerClients();
    }

    private void initUI() {
        setLayout(new BorderLayout(22, 20));
        setBackground(BG_MAIN);
        setBorder(new EmptyBorder(24, 24, 24, 24));

        // ================= PANNEAU GAUCHE : CATALOGUE DISPONIBLE =================
        JPanel leftCard = new JPanel(new BorderLayout(0, 14));
        leftCard.setBackground(Color.WHITE);
        leftCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(3, 0, 0, 0, PRIMARY),
                new EmptyBorder(18, 20, 18, 20)
        ));

        // En-tête propre sur 2 lignes (Zéro chevauchement)
        JPanel headerLeft = new JPanel();
        headerLeft.setLayout(new BoxLayout(headerLeft, BoxLayout.Y_AXIS));
        headerLeft.setOpaque(false);

        JLabel lblTitreMed = new JLabel("Catalogue des Médicaments Disponibles");
        lblTitreMed.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblTitreMed.setForeground(TEXT_DARK);
        lblTitreMed.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel searchRow = new JPanel(new BorderLayout(10, 0));
        searchRow.setOpaque(false);
        searchRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        searchRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSearch = new JLabel("Filtrer par nom :");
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
                chargerMedicaments(txtRecherche.getText().trim());
            }
        });

        searchRow.add(lblSearch, BorderLayout.WEST);
        searchRow.add(txtRecherche, BorderLayout.CENTER);

        headerLeft.add(lblTitreMed);
        headerLeft.add(Box.createRigidArea(new Dimension(0, 12)));
        headerLeft.add(searchRow);

        // Table Médicaments
        String[] colsMed = {"ID", "Médicament", "Prix (DH)", "Stock Dispo", "Expiration"};
        modelMedicaments = new DefaultTableModel(colsMed, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tableMedicaments = new JTable(modelMedicaments);
        styleTable(tableMedicaments);

        JScrollPane scrollMed = new JScrollPane(tableMedicaments);
        scrollMed.getViewport().setBackground(Color.WHITE);
        scrollMed.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));

        // Barre d'ajout au panier
        JPanel addBar = new JPanel(new BorderLayout());
        addBar.setBackground(new Color(248, 250, 252));
        addBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                new EmptyBorder(10, 14, 10, 14)
        ));

        JPanel qtePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        qtePanel.setOpaque(false);
        JLabel lblQte = new JLabel("Quantité à vendre :");
        lblQte.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblQte.setForeground(TEXT_DARK);

        spinnerQuantite = new JSpinner(new SpinnerNumberModel(1, 1, 500, 1));
        spinnerQuantite.setPreferredSize(new Dimension(75, 34));
        spinnerQuantite.setFont(new Font("Segoe UI", Font.BOLD, 14));
        qtePanel.add(lblQte);
        qtePanel.add(spinnerQuantite);

        JButton btnAjouterPanier = createBtn("+ Ajouter au panier", PRIMARY);
        btnAjouterPanier.setPreferredSize(new Dimension(185, 36));
        btnAjouterPanier.addActionListener(e -> ajouterAuPanier());

        addBar.add(qtePanel, BorderLayout.WEST);
        addBar.add(btnAjouterPanier, BorderLayout.EAST);

        leftCard.add(headerLeft, BorderLayout.NORTH);
        leftCard.add(scrollMed, BorderLayout.CENTER);
        leftCard.add(addBar, BorderLayout.SOUTH);

        // ================= PANNEAU DROIT : TICKET & PANIER =================
        JPanel rightCard = new JPanel(new BorderLayout(0, 14));
        rightCard.setBackground(Color.WHITE);
        rightCard.setPreferredSize(new Dimension(450, 0));
        rightCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(3, 0, 0, 0, new Color(13, 148, 136)),
                new EmptyBorder(18, 20, 18, 20)
        ));

        JPanel clientPanel = new JPanel();
        clientPanel.setLayout(new BoxLayout(clientPanel, BoxLayout.Y_AXIS));
        clientPanel.setOpaque(false);

        JLabel lblPanierTitre = new JLabel("Panier & Encaissement");
        lblPanierTitre.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblPanierTitre.setForeground(TEXT_DARK);
        lblPanierTitre.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblClient = new JLabel("Sélectionner le client :");
        lblClient.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblClient.setForeground(new Color(100, 116, 139));
        lblClient.setAlignmentX(Component.LEFT_ALIGNMENT);

        comboClients = new JComboBox<>();
        comboClients.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        comboClients.setBackground(Color.WHITE);
        comboClients.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        comboClients.setAlignmentX(Component.LEFT_ALIGNMENT);

        clientPanel.add(lblPanierTitre);
        clientPanel.add(Box.createRigidArea(new Dimension(0, 12)));
        clientPanel.add(lblClient);
        clientPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        clientPanel.add(comboClients);

        // Table Panier
        String[] colsPanier = {"Médicament", "PU (DH)", "Qté", "Sous-total"};
        modelPanier = new DefaultTableModel(colsPanier, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tablePanier = new JTable(modelPanier);
        styleTable(tablePanier);

        JScrollPane scrollPanier = new JScrollPane(tablePanier);
        scrollPanier.getViewport().setBackground(Color.WHITE);
        scrollPanier.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));

        // Pied du panier
        JPanel footerPanel = new JPanel();
        footerPanel.setLayout(new BoxLayout(footerPanel, BoxLayout.Y_AXIS));
        footerPanel.setOpaque(false);

        JPanel totalBox = new JPanel(new BorderLayout());
        totalBox.setBackground(PRIMARY_LIGHT);
        totalBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(167, 243, 208), 1),
                new EmptyBorder(12, 16, 12, 16)
        ));
        totalBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));

        JLabel lblTotalText = new JLabel("TOTAL À PAYER :");
        lblTotalText.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTotalText.setForeground(PRIMARY);

        lblTotal = new JLabel("0.00 DH");
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTotal.setForeground(PRIMARY);

        totalBox.add(lblTotalText, BorderLayout.WEST);
        totalBox.add(lblTotal, BorderLayout.EAST);

        JPanel actionBtns = new JPanel(new GridLayout(1, 2, 12, 0));
        actionBtns.setOpaque(false);
        actionBtns.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        JButton btnRetirer = createBtn("Retirer la ligne", new Color(220, 38, 38));
        JButton btnValider = createBtn("Valider la Vente", PRIMARY);

        btnRetirer.addActionListener(e -> retirerDuPanier());
        btnValider.addActionListener(e -> validerVente());

        actionBtns.add(btnRetirer);
        actionBtns.add(btnValider);

        footerPanel.add(totalBox);
        footerPanel.add(Box.createRigidArea(new Dimension(0, 12)));
        footerPanel.add(actionBtns);

        rightCard.add(clientPanel, BorderLayout.NORTH);
        rightCard.add(scrollPanier, BorderLayout.CENTER);
        rightCard.add(footerPanel, BorderLayout.SOUTH);

        add(leftCard, BorderLayout.CENTER);
        add(rightCard, BorderLayout.EAST);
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

    private void chargerMedicaments(String motCle) {
        listeMedicamentsActuelle = motCle.isEmpty() ? medicamentDAO.listerTous() : medicamentDAO.rechercherParNom(motCle);
        modelMedicaments.setRowCount(0);
        for (Medicament m : listeMedicamentsActuelle) {
            modelMedicaments.addRow(new Object[]{
                    m.getIdMedicament(),
                    m.getNomMedicament(),
                    String.format("%.2f", m.getPrixUnitaire()),
                    m.getQuantiteStock(),
                    m.getDateExpiration()
            });
        }
    }

    private void chargerClients() {
        comboClients.removeAllItems();
        for (Client c : clientDAO.listerTous()) {
            comboClients.addItem(c);
        }
    }

    private void ajouterAuPanier() {
        int row = tableMedicaments.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Sélectionnez d'abord un médicament dans le tableau.");
            return;
        }

        Medicament med = listeMedicamentsActuelle.get(row);
        int qteDemandee = (int) spinnerQuantite.getValue();

        for (LigneVente lv : panier) {
            if (lv.getIdMedicament() == med.getIdMedicament()) {
                if (lv.getQuantiteVendue() + qteDemandee > med.getQuantiteStock()) {
                    JOptionPane.showMessageDialog(this, "Stock insuffisant ! Disponible : " + med.getQuantiteStock(), "Alerte Stock", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                lv.setQuantiteVendue(lv.getQuantiteVendue() + qteDemandee);
                rafraichirPanier();
                return;
            }
        }

        if (qteDemandee > med.getQuantiteStock()) {
            JOptionPane.showMessageDialog(this, "Stock insuffisant ! Disponible : " + med.getQuantiteStock(), "Alerte Stock", JOptionPane.WARNING_MESSAGE);
            return;
        }

        panier.add(new LigneVente(0, med.getIdMedicament(), med.getNomMedicament(), qteDemandee, med.getPrixUnitaire()));
        spinnerQuantite.setValue(1);
        rafraichirPanier();
    }

    private void retirerDuPanier() {
        int row = tablePanier.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Sélectionnez une ligne du panier à retirer.");
            return;
        }
        panier.remove(row);
        rafraichirPanier();
    }

    private void rafraichirPanier() {
        modelPanier.setRowCount(0);
        double total = 0;
        for (LigneVente lv : panier) {
            double st = lv.getSousTotal();
            total += st;
            modelPanier.addRow(new Object[]{
                    lv.getNomMedicament(),
                    String.format("%.2f", lv.getPrixVente()),
                    lv.getQuantiteVendue(),
                    String.format("%.2f DH", st)
            });
        }
        lblTotal.setText(String.format("%.2f DH", total));
    }

    private void validerVente() {
        if (panier.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Le panier est vide !");
            return;
        }

        Client clientSelectionne = (Client) comboClients.getSelectedItem();
        if (clientSelectionne == null) return;

        double total = panier.stream().mapToDouble(LigneVente::getSousTotal).sum();
        Vente vente = new Vente(0, null, total, utilisateurConnecte.getIdUtilisateur(), clientSelectionne.getIdClient());

        if (venteDAO.enregistrerVente(vente, panier)) {
            afficherTicketCaisse(clientSelectionne, new ArrayList<>(panier), total);
            panier.clear();
            rafraichirPanier();
            chargerMedicaments(txtRecherche.getText().trim());
        } else {
            JOptionPane.showMessageDialog(this, "Erreur lors de l'enregistrement de la vente.", "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void afficherTicketCaisse(Client client, List<LigneVente> lignes, double total) {
        StringBuilder sb = new StringBuilder();
        String dateStr = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date());

        sb.append("==========================================\n");
        sb.append("           PHARMAGEST — MARRAKECH         \n");
        sb.append("             Ticket de Caisse             \n");
        sb.append("==========================================\n");
        sb.append("Date     : ").append(dateStr).append("\n");
        sb.append("Vendeur  : ").append(utilisateurConnecte.getNom()).append("\n");
        sb.append("Client   : ").append(client.getNomClient()).append("\n");
        sb.append("------------------------------------------\n");
        sb.append(String.format("%-20s %4s %12s\n", "Article", "Qté", "Total"));
        sb.append("------------------------------------------\n");

        for (LigneVente lv : lignes) {
            String nom = lv.getNomMedicament().length() > 19 ? lv.getNomMedicament().substring(0, 19) : lv.getNomMedicament();
            sb.append(String.format("%-20s %4d %10.2f DH\n", nom, lv.getQuantiteVendue(), lv.getSousTotal()));
        }

        sb.append("==========================================\n");
        sb.append(String.format("TOTAL PAYÉ : %24.2f DH\n", total));
        sb.append("==========================================\n");
        sb.append("    Merci de votre visite & Bon rétablissement !\n");

        JTextArea area = new JTextArea(sb.toString());
        area.setFont(new Font("Monospaced", Font.PLAIN, 13));
        area.setEditable(false);
        area.setMargin(new Insets(15, 15, 15, 15));

        JOptionPane.showMessageDialog(this, new JScrollPane(area), "Vente Validée — Reçu Client", JOptionPane.PLAIN_MESSAGE);
    }
}