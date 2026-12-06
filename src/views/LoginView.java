package views;

import dao.UtilisateurDAO;
import models.Utilisateur;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginView extends JFrame {
    private JTextField txtLogin;
    private JPasswordField txtPassword;
    private JCheckBox chkShowPass;
    private JButton btnConnexion;
    private UtilisateurDAO utilisateurDAO = new UtilisateurDAO();

    // Palette harmonisée avec DashboardView
    private final Color PRIMARY_DARK = new Color(11, 90, 73);      // Vert Émeraude Profond
    private final Color PRIMARY_MAIN = new Color(16, 124, 101);    // Vert Émeraude Vif
    private final Color TEXT_DARK = new Color(30, 41, 59);
    private final Color TEXT_MUTED = new Color(100, 116, 139);
    private final Color BORDER_COLOR = new Color(203, 213, 225);

    public LoginView() {
        initUI();
    }

    private void initUI() {
        setTitle("PharmaGest — Authentification");
        setSize(860, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new GridLayout(1, 2));

        // ================= PANNEAU GAUCHE : IDENTITÉ PHARMACIE =================
        JPanel leftPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, PRIMARY_DARK, getWidth(), getHeight(), PRIMARY_MAIN);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setBorder(new EmptyBorder(55, 40, 55, 40));

        // Croix médicale vectorielle dessinée proprement (zéro carré cassé)
        JPanel crossLogo = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int cx = getWidth() / 2;
                int cy = getHeight() / 2;

                // Cercle translucide derrière la croix
                g2.setColor(new Color(255, 255, 255, 30));
                g2.fillOval(cx - 42, cy - 42, 84, 84);

                // Croix blanche
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(cx - 9, cy - 26, 18, 52, 6, 6);
                g2.fillRoundRect(cx - 26, cy - 9, 52, 18, 6, 6);
            }
        };
        crossLogo.setOpaque(false);
        crossLogo.setMaximumSize(new Dimension(100, 95));
        crossLogo.setPreferredSize(new Dimension(100, 95));
        crossLogo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblAppName = new JLabel("PharmaGest");
        lblAppName.setFont(new Font("Segoe UI", Font.BOLD, 32));
        lblAppName.setForeground(Color.WHITE);
        lblAppName.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblSubtitle = new JLabel("<html><center>Plateforme Professionnelle de Gestion<br>Stocks • Ventes • Approvisionnements</center></html>");
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblSubtitle.setForeground(new Color(209, 250, 229));
        lblSubtitle.setHorizontalAlignment(SwingConstants.CENTER);
        lblSubtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblFooterLeft = new JLabel("Système Sécurisé • Accès Restreint");
        lblFooterLeft.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblFooterLeft.setForeground(new Color(167, 243, 208));
        lblFooterLeft.setAlignmentX(Component.CENTER_ALIGNMENT);

        leftPanel.add(Box.createVerticalGlue());
        leftPanel.add(crossLogo);
        leftPanel.add(Box.createRigidArea(new Dimension(0, 14)));
        leftPanel.add(lblAppName);
        leftPanel.add(Box.createRigidArea(new Dimension(0, 12)));
        leftPanel.add(lblSubtitle);
        leftPanel.add(Box.createVerticalGlue());
        leftPanel.add(lblFooterLeft);

        // ================= PANNEAU DROIT : FORMULAIRE DE CONNEXION =================
        JPanel rightPanel = new JPanel();
        rightPanel.setBackground(Color.WHITE);
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setBorder(new EmptyBorder(48, 45, 48, 45));

        JLabel lblBienvenue = new JLabel("Connexion");
        lblBienvenue.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblBienvenue.setForeground(TEXT_DARK);
        lblBienvenue.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSousTitre = new JLabel("Veuillez saisir vos identifiants d'accès");
        lblSousTitre.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSousTitre.setForeground(TEXT_MUTED);
        lblSousTitre.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblUser = new JLabel("Identifiant (Login)");
        lblUser.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblUser.setForeground(TEXT_DARK);
        lblUser.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtLogin = new JTextField();
        styleInput(txtLogin);

        JLabel lblPass = new JLabel("Mot de passe");
        lblPass.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblPass.setForeground(TEXT_DARK);
        lblPass.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtPassword = new JPasswordField();
        styleInput(txtPassword);

        chkShowPass = new JCheckBox("Afficher le mot de passe");
        chkShowPass.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        chkShowPass.setForeground(TEXT_MUTED);
        chkShowPass.setBackground(Color.WHITE);
        chkShowPass.setFocusPainted(false);
        chkShowPass.setAlignmentX(Component.LEFT_ALIGNMENT);
        chkShowPass.addActionListener(e -> {
            if (chkShowPass.isSelected()) {
                txtPassword.setEchoChar((char) 0);
            } else {
                txtPassword.setEchoChar('•');
            }
        });

        btnConnexion = new JButton("Accéder à l'espace");
        btnConnexion.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnConnexion.setForeground(Color.WHITE);
        btnConnexion.setBackground(PRIMARY_DARK);
        btnConnexion.setFocusPainted(false);
        btnConnexion.setBorderPainted(false);
        btnConnexion.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnConnexion.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btnConnexion.setAlignmentX(Component.LEFT_ALIGNMENT);

        btnConnexion.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) { btnConnexion.setBackground(PRIMARY_MAIN); }
            public void mouseExited(java.awt.event.MouseEvent evt) { btnConnexion.setBackground(PRIMARY_DARK); }
        });

        btnConnexion.addActionListener(e -> seConnecter());
        txtPassword.addActionListener(e -> seConnecter());

        rightPanel.add(lblBienvenue);
        rightPanel.add(Box.createRigidArea(new Dimension(0, 4)));
        rightPanel.add(lblSousTitre);
        rightPanel.add(Box.createRigidArea(new Dimension(0, 28)));
        rightPanel.add(lblUser);
        rightPanel.add(Box.createRigidArea(new Dimension(0, 6)));
        rightPanel.add(txtLogin);
        rightPanel.add(Box.createRigidArea(new Dimension(0, 16)));
        rightPanel.add(lblPass);
        rightPanel.add(Box.createRigidArea(new Dimension(0, 6)));
        rightPanel.add(txtPassword);
        rightPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        rightPanel.add(chkShowPass);
        rightPanel.add(Box.createRigidArea(new Dimension(0, 22)));
        rightPanel.add(btnConnexion);

        mainPanel.add(leftPanel);
        mainPanel.add(rightPanel);
        add(mainPanel);
    }

    private void styleInput(JTextField field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(6, 12, 6, 12)
        ));
    }

    private void seConnecter() {
        String login = txtLogin.getText().trim();
        String mdp = new String(txtPassword.getPassword()).trim();

        if (login.isEmpty() || mdp.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Veuillez remplir tous les champs.", "Champs requis", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Utilisateur user = utilisateurDAO.authentifier(login, mdp);
        if (user != null) {
            new DashboardView(user).setVisible(true);
            this.dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Identifiant ou mot de passe incorrect !", "Accès refusé", JOptionPane.ERROR_MESSAGE);
        }
    }
}