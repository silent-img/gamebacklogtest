package view;

import controller.BacklogController;
import model.Jogo;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.io.File;
import java.util.List;

public class BacklogView extends JFrame {
    private final BacklogController controller;

    public BacklogView() {
        controller = new BacklogController();
        setTitle("Backlog de Jogos");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);

        JTabbedPane tabbedPane = new JTabbedPane();

        tabbedPane.add("PC", criarPainelPlataforma("PC", new String[]{"Steam", "Epic Games", "Xbox", "Riot Games"}));
        tabbedPane.add("PlayStation", criarPainelPlataforma("PlayStation", new String[]{"Física", "Digital", "PS Plus"}));
        tabbedPane.add("Nintendo", criarPainelPlataforma("Nintendo", new String[]{"Física", "Digital", "PS Plus"}));

        add(tabbedPane);
    }

    private JPanel criarPainelPlataforma(String plataforma, String[] tiposPlataforma) {
        JPanel painel = new JPanel(new BorderLayout());

        JLabel totalLabel = new JLabel("Total: R$ 0.00");
        totalLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        painel.add(totalLabel, BorderLayout.NORTH);

        String[] colunas = {"Nome", "Plataforma", "Valor pago", "Status", "Nota"};
        DefaultTableModel tableModel = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable tabela = new JTable(tableModel);

        // Ícones na coluna Nome (índice 0)
        tabela.getColumnModel().getColumn(0).setCellRenderer(new TableCellRenderer() {
            JLabel label = new JLabel();

            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                label.setOpaque(true);
                if (isSelected) {
                    label.setBackground(table.getSelectionBackground());
                    label.setForeground(table.getSelectionForeground());
                } else {
                    label.setBackground(table.getBackground());
                    label.setForeground(table.getForeground());
                }

                String nome = (String) value;
                List<Jogo> jogos = controller.getJogosPorPlataforma(plataforma);
                Jogo jogo = (row < jogos.size()) ? jogos.get(row) : null;

                label.setText(nome);
                label.setIcon(null);

                if (jogo != null && jogo.getCaminhoIcone() != null) {
                    ImageIcon icon = carregarIcone(jogo.getCaminhoIcone(), 24, 24);
                    if (icon != null) label.setIcon(icon);
                }
                label.setIconTextGap(8);
                return label;
            }
        });

        // Centralizar conteúdo das colunas restantes
        DefaultTableCellRenderer centroRenderer = new DefaultTableCellRenderer();
        centroRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 1; i < tabela.getColumnCount(); i++) {
            tabela.getColumnModel().getColumn(i).setCellRenderer(centroRenderer);
        }

        // Estilizar cabeçalho
        JTableHeader header = tabela.getTableHeader();
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 32));
        header.setBackground(new Color(45, 47, 58));
        header.setForeground(Color.WHITE);
        header.setFont(new Font("SansSerif", Font.BOLD, 14));
        ((DefaultTableCellRenderer) header.getDefaultRenderer()).setHorizontalAlignment(SwingConstants.CENTER);

        // Linhas finas entre os itens
        tabela.setShowHorizontalLines(true);
        tabela.setShowVerticalLines(true);
        tabela.setGridColor(new Color(100, 100, 100));
        tabela.setIntercellSpacing(new Dimension(1, 1));
        tabela.setRowHeight(40);

        JScrollPane scrollPane = new JScrollPane(tabela);
        painel.add(scrollPane, BorderLayout.CENTER);

        JPanel botoes = new JPanel();
        JButton btnAdicionar = criarBotaoComIcone("Adicionar", "icons/add.png");
        JButton btnEditar = criarBotaoComIcone("Editar", "icons/edit.png");
        JButton btnRemover = criarBotaoComIcone("Remover", "icons/remove.png");
        botoes.add(btnAdicionar);
        botoes.add(btnEditar);
        botoes.add(btnRemover);
        painel.add(botoes, BorderLayout.SOUTH);

        atualizarTabela(plataforma, tableModel, totalLabel);

        btnAdicionar.addActionListener(e -> {
            Jogo novo = mostrarFormularioJogo(null, plataforma, tiposPlataforma);
            if (novo != null) {
                controller.adicionarJogo(novo);
                atualizarTabela(plataforma, tableModel, totalLabel);
            }
        });

        btnEditar.addActionListener(e -> {
            int linha = tabela.getSelectedRow();
            if (linha == -1) {
                JOptionPane.showMessageDialog(this, "Selecione um jogo para editar.");
                return;
            }
            String nomeSelecionado = (String) tableModel.getValueAt(linha, 0);
            Jogo original = controller.getJogosPorPlataforma(plataforma).stream()
                    .filter(j -> j.getNome().equals(nomeSelecionado))
                    .findFirst().orElse(null);
            if (original != null) {
                Jogo editado = mostrarFormularioJogo(original, plataforma, tiposPlataforma);
                if (editado != null) {
                    controller.editarJogo(original, editado);
                    atualizarTabela(plataforma, tableModel, totalLabel);
                }
            }
        });

        btnRemover.addActionListener(e -> {
            int linha = tabela.getSelectedRow();
            if (linha == -1) {
                JOptionPane.showMessageDialog(this, "Selecione um jogo para remover.");
                return;
            }
            String nomeSelecionado = (String) tableModel.getValueAt(linha, 0);
            Jogo selecionado = controller.getJogosPorPlataforma(plataforma).stream()
                    .filter(j -> j.getNome().equals(nomeSelecionado))
                    .findFirst().orElse(null);
            if (selecionado != null) {
                int confirm = JOptionPane.showConfirmDialog(this, "Deseja realmente remover?", "Confirmação", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    controller.removerJogo(selecionado);
                    atualizarTabela(plataforma, tableModel, totalLabel);
                }
            }
        });

        return painel;
    }

    private JButton criarBotaoComIcone(String texto, String caminhoIcone) {
        JButton botao = new JButton(texto);
        ImageIcon icon = carregarIcone(caminhoIcone, 20, 20);
        if (icon != null) {
            botao.setIcon(icon);
            botao.setHorizontalTextPosition(SwingConstants.RIGHT);
            botao.setIconTextGap(8);
        }
        botao.setPreferredSize(new Dimension(120, 40));
        botao.setFocusPainted(false);
        return botao;
    }

    private ImageIcon carregarIcone(String caminho, int largura, int altura) {
        File file = new File(caminho);
        if (!file.exists()) return null;
        ImageIcon icon = new ImageIcon(caminho);
        Image img = icon.getImage().getScaledInstance(largura, altura, Image.SCALE_SMOOTH);
        return new ImageIcon(img);
    }

    private void atualizarTabela(String plataforma, DefaultTableModel model, JLabel totalLabel) {
        model.setRowCount(0);
        List<Jogo> jogos = controller.getJogosPorPlataforma(plataforma);
        for (Jogo j : jogos) {
            model.addRow(new Object[]{
                    j.getNome(),
                    j.getTipoPlataforma(),
                    String.format("R$ %.2f", j.getValorGasto()),
                    j.getStatus(),
                    j.getNota()
            });
        }
        totalLabel.setText("Total: R$ " + String.format("%.2f", controller.getValorTotal(plataforma)));
    }

    private Jogo mostrarFormularioJogo(Jogo original, String plataforma, String[] tiposPlataforma) {
        JTextField nomeField = new JTextField(original != null ? original.getNome() : "");
        JComboBox<String> tipoCombo = new JComboBox<>(tiposPlataforma);
        if (original != null) tipoCombo.setSelectedItem(original.getTipoPlataforma());

        JTextField valorField = new JTextField(original != null ? String.valueOf(original.getValorGasto()) : "");
        JComboBox<String> statusCombo = new JComboBox<>(new String[]{
                "Não iniciado", "Em processo", "Live Service", "Campanha Completa",
                "Abandonado", "Multiplayer", "Comprei pq tava barato"
        });
        if (original != null) statusCombo.setSelectedItem(original.getStatus());

        JSpinner notaSpinner = new JSpinner(new SpinnerNumberModel(original != null ? original.getNota() : 0, 0, 10, 1));
        JTextField iconeField = new JTextField(original != null ? original.getCaminhoIcone() : "");

        JPanel panel = new JPanel(new GridLayout(0, 2));
        panel.add(new JLabel("Nome:")); panel.add(nomeField);
        panel.add(new JLabel("Tipo:")); panel.add(tipoCombo);
        panel.add(new JLabel("Valor gasto:")); panel.add(valorField);
        panel.add(new JLabel("Status:")); panel.add(statusCombo);
        panel.add(new JLabel("Nota:")); panel.add(notaSpinner);
        panel.add(new JLabel("Caminho do Ícone (opcional):")); panel.add(iconeField);

        int result = JOptionPane.showConfirmDialog(this, panel,
                original == null ? "Adicionar Jogo" : "Editar Jogo",
                JOptionPane.OK_CANCEL_OPTION);

        if (result == JOptionPane.OK_OPTION) {
            try {
                String nome = nomeField.getText().trim();
                String tipo = (String) tipoCombo.getSelectedItem();
                double valor = Double.parseDouble(valorField.getText());
                String status = (String) statusCombo.getSelectedItem();
                int nota = (int) notaSpinner.getValue();
                String icone = iconeField.getText().trim();
                if (icone.isEmpty()) icone = null;

                return new Jogo(nome, plataforma, tipo, valor, status, nota, icone);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erro ao processar dados.");
            }
        }
        return null;
    }
}