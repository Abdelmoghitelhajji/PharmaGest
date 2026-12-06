package views;

import dao.UtilisateurDAO;
import models.Utilisateur;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class UtilisateurView extends JPanel {
    private UtilisateurDAO utilisateurDAO = new UtilisateurDAO();
    private JTable table;
    private DefaultTableModel model;
    private JTextField txtNom, txtLogin;
    private JPasswordField txtPassword;
    private JComboBox<String> comboRole;

    private final Color PRIMARY = new Color(11, 90, 73);
    private final Color PRIMARY_LIGHT = new Color(236, 253, 245);
    private final Color BG_MAIN = new Color(244, 247, 246);
    private final Color BORDER_COLOR = new Color(226, 232, 240);

    public UtilisateurView() {
        initUI();
        chargerUtilisateurs();
    }

    private void initUI() {
        setLayout(new BorderLayout(22, 20));
        setBackground(BG_MAIN);
        setBorder(new EmptyBorder(24, 24, 24, 24));

        JPanel leftCard = new JPanel(new BorderLayout(0, 15));
        leftCard.setBackground(Color.WHITE);
        leftCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(3, 0, 0, 0, PRIMARY),
                new EmptyBorder(18, 20, 18, 20)
        ));

        JLabel lblTitre = new JLabel("Comptes & Droits d'Accès");
        lblTitre.setFont(new Font("Segoe UI", Font.BOLD, 17));

        model = new DefaultTableModel(new String[]{"ID", "Nom Complet", "Identifiant (Login)", "Rôle"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        table.setRowHeight(32);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setGridColor(new Color(241, 245, 249));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBackground(PRIMARY_LIGHT);
        table.getTableHeader().setForeground(PRIMARY);

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));

        JButton btnSupprimer = new JButton("Supprimer le compte sélectionné");
        btnSupprimer.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnSupprimer.setForeground(Color.WHITE);
        btnSupprimer.setBackground(new Color(220, 38, 38));
        btnSupprimer.setFocusPainted(false);
        btnSupprimer.setBorderPainted(false);
        btnSupprimer.setPreferredSize(new Dimension(0, 40));
        btnSupprimer.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSupprimer.addActionListener(e -> supprimerUtilisateur());

        leftCard.add(lblTitre, BorderLayout.NORTH);
        leftCard.add(scroll, BorderLayout.CENTER);
        leftCard.add(btnSupprimer, BorderLayout.SOUTH);

        JPanel rightCard = new JPanel();
        rightCard.setBackground(Color.WHITE);
        rightCard.setPreferredSize(new Dimension(340, 0));
        rightCard.setLayout(new BoxLayout(rightCard, BoxLayout.Y_AXIS));
        rightCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(3, 0, 0, 0, new Color(37, 99, 235)),
                new EmptyBorder(18, 20, 18, 20)
        ));

        JLabel lblForm = new JLabel("Créer un Nouvel Utilisateur");
        lblForm.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblForm.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtNom = createField();
        txtLogin = createField();
        txtPassword = new JPasswordField();
        txtPassword.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        txtPassword.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtPassword.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(4, 10, 4, 10)
        ));

        comboRole = new JComboBox<>(new String[]{"Vendeur", "Admin"});
        comboRole.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        comboRole.setBackground(Color.WHITE);
        comboRole.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        comboRole.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnAjouter = new JButton("Enregistrer le compte");
        btnAjouter.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnAjouter.setForeground(Color.WHITE);
        btnAjouter.setBackground(PRIMARY);
        btnAjouter.setFocusPainted(false);
        btnAjouter.setBorderPainted(false);
        btnAjouter.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnAjouter.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnAjouter.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnAjouter.addActionListener(e -> ajouterUtilisateur());

        rightCard.add(lblForm);
        rightCard.add(Box.createRigidArea(new Dimension(0, 15)));
        addRow(rightCard, "Nom complet *", txtNom);
        addRow(rightCard, "Identifiant (Login) *", txtLogin);

        JLabel lblPass = new JLabel("Mot de passe *");
        lblPass.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblPass.setAlignmentX(Component.LEFT_ALIGNMENT);
        rightCard.add(lblPass);
        rightCard.add(Box.createRigidArea(new Dimension(0, 4)));
        rightCard.add(txtPassword);
        rightCard.add(Box.createRigidArea(new Dimension(0, 12)));

        JLabel lblRole = new JLabel("Rôle d'accès *");
        lblRole.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblRole.setAlignmentX(Component.LEFT_ALIGNMENT);
        rightCard.add(lblRole);
        rightCard.add(Box.createRigidArea(new Dimension(0, 4)));
        rightCard.add(comboRole);
        rightCard.add(Box.createRigidArea(new Dimension(0, 20)));
        rightCard.add(btnAjouter);

        add(leftCard, BorderLayout.CENTER);
        add(rightCard, BorderLayout.EAST);
    }

    private void chargerUtilisateurs() {
        model.setRowCount(0);
        for (Utilisateur u : utilisateurDAO.listerTous()) model.addRow(new Object[]{u.getIdUtilisateur(), u.getNom(), u.getLogin(), u.getRole()});
    }

    private void ajouterUtilisateur() {
        String nom = txtNom.getText().trim();
        String login = txtLogin.getText().trim();
        String pass = new String(txtPassword.getPassword()).trim();
        String role = (String) comboRole.getSelectedItem();
        if (nom.isEmpty() || login.isEmpty() || pass.isEmpty()) return;
        if (utilisateurDAO.ajouter(new Utilisateur(0, nom, login, pass, role))) {
            JOptionPane.showMessageDialog(this, "Utilisateur créé !");
            txtNom.setText(""); txtLogin.setText(""); txtPassword.setText("");
            chargerUtilisateurs();
        } else {
            JOptionPane.showMessageDialog(this, "Ce login existe déjà.", "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void supprimerUtilisateur() {
        int r = table.getSelectedRow();
        if (r == -1) return;
        int id = Integer.parseInt(model.getValueAt(r, 0).toString());
        if (id == 1) {
            JOptionPane.showMessageDialog(this, "Impossible de supprimer l'administrateur principal !");
            return;
        }
        if (utilisateurDAO.supprimer(id)) chargerUtilisateurs();
    }

    private JTextField createField() {
        JTextField f = new JTextField();
        f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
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
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        c.add(l);
        c.add(Box.createRigidArea(new Dimension(0, 4)));
        c.add(f);
        c.add(Box.createRigidArea(new Dimension(0, 12)));
    }
}