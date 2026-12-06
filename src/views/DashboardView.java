package views;

import dao.MedicamentDAO;
import dao.VenteDAO;
import models.Medicament;
import models.Utilisateur;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DashboardView extends JFrame {
    private Utilisateur utilisateurConnecte;
    private JPanel contentPanel;
    private CardLayout cardLayout;
    private JButton boutonActif = null;

    // Labels dynamiques du Header
    private JLabel lblHeaderTitle;
    private JLabel lblHeaderSubtitle;

    private final Color SIDEBAR_BG = new Color(11, 90, 73);
    private final Color SIDEBAR_HOVER = new Color(16, 124, 101);
    private final Color SIDEBAR_ACTIVE = new Color(20, 150, 122);
    private final Color ACCENT_GREEN = new Color(16, 124, 101);
    private final Color BG_MAIN = new Color(244, 247, 246);
    private final Color TEXT_DARK = new Color(30, 41, 59);
    private final Color TEXT_MUTED = new Color(100, 116, 139);

    public DashboardView(Utilisateur user) {
        this.utilisateurConnecte = user;
        initUI();
    }

    private void initUI() {
        setTitle("PharmaGest — Gestion de Pharmacie (" + utilisateurConnecte.getRole() + ")");
        setSize(1240, 740);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // ================= SIDEBAR À DROITE =================
        JPanel sidebar = new JPanel();
        sidebar.setBackground(SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(255, getHeight()));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(25, 16, 25, 16));

        JPanel brandPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        brandPanel.setOpaque(false);
        brandPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        brandPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblPlus = new JLabel("+");
        lblPlus.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblPlus.setForeground(new Color(167, 243, 208));

        JLabel lblBrand = new JLabel("PharmaGest");
        lblBrand.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblBrand.setForeground(Color.WHITE);

        brandPanel.add(lblPlus);
        brandPanel.add(lblBrand);
        sidebar.add(brandPanel);

        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(255, 255, 255, 50));
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sidebar.add(Box.createRigidArea(new Dimension(0, 15)));
        sidebar.add(sep);
        sidebar.add(Box.createRigidArea(new Dimension(0, 20)));

        JButton btnAccueil = addMenuButton(sidebar, "   Tableau de bord", "ACCUEIL",
                "Vue d'ensemble & Indicateurs", "Suivi en temps réel de l'activité et des alertes de stock");
        addMenuButton(sidebar, "   Nouvelle Vente", "VENTES",
                "Point de Vente & Encaissement", "Enregistrement rapide des ventes et édition des reçus");
        addMenuButton(sidebar, "   Médicaments & Stock", "MEDICAMENTS",
                "Catalogue & Inventaire", "Gestion des références, prix, dates d'expiration et seuils");
        addMenuButton(sidebar, "   Approvisionnements", "APPRO",
                "Réception Commandes Fournisseurs", "Mise à jour automatique des stocks entrants");
        addMenuButton(sidebar, "   Clients & Fournisseurs", "TIERS",
                "Répertoire des Partenaires", "Gestion de la base clients et des laboratoires fournisseurs");

        if ("Admin".equalsIgnoreCase(utilisateurConnecte.getRole())) {
            addMenuButton(sidebar, "   Utilisateurs", "UTILISATEURS",
                    "Administration des Comptes", "Contrôle des accès et des rôles (Admin / Vendeur)");
        }

        setActiveButton(btnAccueil);

        sidebar.add(Box.createVerticalGlue());

        JButton btnLogout = new JButton("   Déconnexion");
        btnLogout.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnLogout.setForeground(new Color(254, 202, 202));
        btnLogout.setBackground(new Color(153, 27, 27));
        btnLogout.setHorizontalAlignment(SwingConstants.LEFT);
        btnLogout.setBorder(new EmptyBorder(12, 16, 12, 16));
        btnLogout.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btnLogout.setFocusPainted(false);
        btnLogout.setBorderPainted(false);
        btnLogout.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogout.addActionListener(e -> {
            new LoginView().setVisible(true);
            this.dispose();
        });
        sidebar.add(btnLogout);

        // ================= ZONE PRINCIPALE =================
        JPanel mainContainer = new JPanel(new BorderLayout());

        // HEADER PROFESSIONNEL & DYNAMIQUE
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Color.WHITE);
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(226, 232, 240)),
                new EmptyBorder(14, 26, 14, 26)
        ));

        JPanel titleGroup = new JPanel();
        titleGroup.setLayout(new BoxLayout(titleGroup, BoxLayout.Y_AXIS));
        titleGroup.setOpaque(false);

        lblHeaderTitle = new JLabel("Vue d'ensemble & Indicateurs");
        lblHeaderTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblHeaderTitle.setForeground(TEXT_DARK);

        lblHeaderSubtitle = new JLabel("Suivi en temps réel de l'activité et des alertes de stock");
        lblHeaderSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblHeaderSubtitle.setForeground(TEXT_MUTED);

        titleGroup.add(lblHeaderTitle);
        titleGroup.add(Box.createRigidArea(new Dimension(0, 2)));
        titleGroup.add(lblHeaderSubtitle);

        JPanel rightHeaderGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        rightHeaderGroup.setOpaque(false);

        String dateAujourdhui = new SimpleDateFormat("EEEE dd MMM yyyy", Locale.FRENCH).format(new Date());
        dateAujourdhui = dateAujourdhui.substring(0, 1).toUpperCase() + dateAujourdhui.substring(1);

        JLabel lblDate = new JLabel("  " + dateAujourdhui + "  ");
        lblDate.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblDate.setForeground(TEXT_MUTED);
        lblDate.setOpaque(true);
        lblDate.setBackground(new Color(248, 250, 252));
        lblDate.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 1, true),
                new EmptyBorder(7, 10, 7, 10)
        ));

        JPanel profileCard = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        profileCard.setBackground(new Color(236, 253, 245));
        profileCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(167, 243, 208), 1, true),
                new EmptyBorder(3, 8, 3, 12)
        ));

        String initiale = utilisateurConnecte.getNom().substring(0, 1).toUpperCase();
        JPanel avatar = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(SIDEBAR_BG);
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(initiale)) / 2;
                int y = ((getHeight() - fm.getHeight()) / 2) + fm.getAscent();
                g2.drawString(initiale, x, y);
            }
        };
        avatar.setPreferredSize(new Dimension(30, 30));
        avatar.setOpaque(false);

        JPanel userTexts = new JPanel();
        userTexts.setLayout(new BoxLayout(userTexts, BoxLayout.Y_AXIS));
        userTexts.setOpaque(false);

        JLabel lblUserName = new JLabel(utilisateurConnecte.getNom());
        lblUserName.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblUserName.setForeground(TEXT_DARK);

        JLabel lblUserRole = new JLabel(utilisateurConnecte.getRole().toUpperCase());
        lblUserRole.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblUserRole.setForeground(ACCENT_GREEN);

        userTexts.add(lblUserName);
        userTexts.add(lblUserRole);

        profileCard.add(avatar);
        profileCard.add(userTexts);

        rightHeaderGroup.add(lblDate);
        rightHeaderGroup.add(profileCard);

        topBar.add(titleGroup, BorderLayout.WEST);
        topBar.add(rightHeaderGroup, BorderLayout.EAST);

        // Contenu dynamique
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(BG_MAIN);

        contentPanel.add(creerAccueilPanel(), "ACCUEIL");
        contentPanel.add(new VenteView(utilisateurConnecte), "VENTES");
        contentPanel.add(new MedicamentView(utilisateurConnecte), "MEDICAMENTS");
        contentPanel.add(new ApprovisionnementView(utilisateurConnecte), "APPRO");
        contentPanel.add(new TiersView(utilisateurConnecte), "TIERS");
        contentPanel.add(new UtilisateurView(), "UTILISATEURS");

        mainContainer.add(topBar, BorderLayout.NORTH);
        mainContainer.add(contentPanel, BorderLayout.CENTER);

        add(mainContainer, BorderLayout.CENTER);
        add(sidebar, BorderLayout.EAST);
    }

    private JButton addMenuButton(JPanel sidebar, String text, String cardName, String pageTitle, String pageSubtitle) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setForeground(new Color(236, 253, 245));
        btn.setBackground(SIDEBAR_BG);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(new EmptyBorder(12, 16, 12, 16));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (btn != boutonActif) btn.setBackground(SIDEBAR_HOVER);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                if (btn != boutonActif) btn.setBackground(SIDEBAR_BG);
            }
        });

        btn.addActionListener(e -> {
            setActiveButton(btn);
            lblHeaderTitle.setText(pageTitle);
            lblHeaderSubtitle.setText(pageSubtitle);

            switch (cardName) {
                case "ACCUEIL" -> contentPanel.add(creerAccueilPanel(), "ACCUEIL");
                case "VENTES" -> contentPanel.add(new VenteView(utilisateurConnecte), "VENTES");
                case "MEDICAMENTS" -> contentPanel.add(new MedicamentView(utilisateurConnecte), "MEDICAMENTS");
                case "APPRO" -> contentPanel.add(new ApprovisionnementView(utilisateurConnecte), "APPRO");
                case "TIERS" -> contentPanel.add(new TiersView(utilisateurConnecte), "TIERS");
                case "UTILISATEURS" -> contentPanel.add(new UtilisateurView(), "UTILISATEURS");
            }
            cardLayout.show(contentPanel, cardName);
        });

        sidebar.add(btn);
        sidebar.add(Box.createRigidArea(new Dimension(0, 8)));
        return btn;
    }

    private void setActiveButton(JButton btn) {
        if (boutonActif != null) {
            boutonActif.setBackground(SIDEBAR_BG);
            boutonActif.setBorder(new EmptyBorder(12, 16, 12, 16));
        }
        boutonActif = btn;
        boutonActif.setBackground(SIDEBAR_ACTIVE);
        boutonActif.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, Color.WHITE),
                new EmptyBorder(12, 12, 12, 16)
        ));
    }

    private JPanel creerAccueilPanel() {
        JPanel panel = new JPanel(new BorderLayout(20, 20));
        panel.setBackground(BG_MAIN);
        panel.setBorder(new EmptyBorder(24, 24, 24, 24));

        MedicamentDAO medDAO = new MedicamentDAO();
        VenteDAO venteDAO = new VenteDAO();

        List<Medicament> tousMeds = medDAO.listerTous();
        List<Medicament> alertes = medDAO.listerAlertesStock();
        double caJour = venteDAO.getChiffreAffairesJour();
        int nbVentes = venteDAO.getNombreVentesJour();

        // Ligne des 4 cartes KPI
        JPanel cardsGrid = new JPanel(new GridLayout(1, 4, 20, 0));
        cardsGrid.setOpaque(false);
        cardsGrid.setPreferredSize(new Dimension(0, 120));

        cardsGrid.add(creerKpiCard("Chiffre d'Affaires (Jour)", String.format("%.2f DH", caJour), new Color(11, 90, 73)));
        cardsGrid.add(creerKpiCard("Ventes du Jour", nbVentes + " ventes", new Color(13, 148, 136)));
        cardsGrid.add(creerKpiCard("Total Médicaments", tousMeds.size() + " références", new Color(37, 99, 235)));
        cardsGrid.add(creerKpiCard("Alertes Rupture Stock", alertes.size() + " produits", new Color(217, 119, 6)));

        // Carte Tableau Surveillance des Stocks
        JPanel tableCard = new JPanel(new BorderLayout(0, 14));
        tableCard.setBackground(Color.WHITE);
        tableCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(3, 0, 0, 0, SIDEBAR_BG),
                new EmptyBorder(18, 20, 18, 20)
        ));

        JPanel cardHeader = new JPanel(new BorderLayout());
        cardHeader.setOpaque(false);

        JLabel lblAlertesTitle = new JLabel("Surveillance des Stocks & Réapprovisionnement");
        lblAlertesTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblAlertesTitle.setForeground(TEXT_DARK);

        JLabel lblBadge = new JLabel("  Stock ≤ Seuil Minimal  ");
        lblBadge.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblBadge.setForeground(new Color(180, 83, 9));
        lblBadge.setOpaque(true);
        lblBadge.setBackground(new Color(254, 243, 199));
        lblBadge.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(253, 230, 138), 1, true),
                new EmptyBorder(4, 10, 4, 10)
        ));

        cardHeader.add(lblAlertesTitle, BorderLayout.WEST);
        cardHeader.add(lblBadge, BorderLayout.EAST);

        String[] cols = {"ID", "Médicament", "Prix Unitaire (DH)", "Stock Actuel", "Seuil Minimal", "Date Expiration"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        for (Medicament m : alertes) {
            model.addRow(new Object[]{
                    m.getIdMedicament(),
                    m.getNomMedicament(),
                    String.format("%.2f", m.getPrixUnitaire()),
                    m.getQuantiteStock(),
                    m.getSeuilMinimal(),
                    m.getDateExpiration()
            });
        }

        JTable table = new JTable(model);
        table.setRowHeight(34);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setGridColor(new Color(241, 245, 249));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(236, 253, 245));
        table.getTableHeader().setForeground(SIDEBAR_BG);

        table.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean isSel, boolean hasFocus, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, val, isSel, hasFocus, r, c);
                if (!isSel) {
                    comp.setForeground(new Color(180, 83, 9));
                    comp.setFont(new Font("Segoe UI", Font.BOLD, 13));
                }
                return comp;
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240), 1));

        tableCard.add(cardHeader, BorderLayout.NORTH);
        tableCard.add(scrollPane, BorderLayout.CENTER);

        panel.add(cardsGrid, BorderLayout.NORTH);
        panel.add(tableCard, BorderLayout.CENTER);
        return panel;
    }

    private JPanel creerKpiCard(String titre, String valeur, Color accentColor) {
        JPanel card = new JPanel();
        card.setBackground(Color.WHITE);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 5, 0, 0, accentColor),
                new EmptyBorder(20, 20, 20, 20)
        ));

        JLabel lblTitre = new JLabel(titre);
        lblTitre.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTitre.setForeground(TEXT_MUTED);

        JLabel lblValeur = new JLabel(valeur);
        lblValeur.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblValeur.setForeground(new Color(15, 23, 42));

        card.add(lblTitre);
        card.add(Box.createRigidArea(new Dimension(0, 10)));
        card.add(lblValeur);
        return card;
    }
}