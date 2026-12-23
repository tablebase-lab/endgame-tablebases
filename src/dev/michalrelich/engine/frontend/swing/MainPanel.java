package dev.michalrelich.engine.frontend.swing;

import dev.michalrelich.engine.boardconversions.FENConversion;
import dev.michalrelich.engine.frontend.Board;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.net.URI;
import java.util.List;

import static dev.michalrelich.engine.frontend.ThreePieceEGTBOutput.*;

public class MainPanel extends JPanel {

    private final App app;

    private final JPanel inputPanel;
    private final ChessPanel chessPanel;
    private final JPanel resultPanel;
    private final JPanel sidePanel;
    private final JPanel bestMovesPanel;
    private final JPanel worstMovesPanel;
    private final JPanel aboutPanel;

    private final JTextField fenField = new JTextField();
    private final JButton loadButton = new JButton("Load Position");
    private final JButton lichessButton = new JButton("Open on Lichess");

    private final JLabel resultLabel = new JLabel("—", SwingConstants.CENTER);
    private final JLabel sideLabel = new JLabel("—", SwingConstants.CENTER);

    private final DefaultTableModel bestMovesModel = new DefaultTableModel(new String[]{"Move", "Result"}, 3);

    private final DefaultTableModel worstMovesModel = new DefaultTableModel(new String[]{"Move", "Result"}, 3);

    public MainPanel(ChessPanel chessPanel, App app) {
        this.chessPanel = chessPanel;
        this.app = app;

        inputPanel = new JPanel(new BorderLayout());
        resultPanel = new JPanel(new BorderLayout());
        sidePanel = new JPanel(new BorderLayout());
        bestMovesPanel = new JPanel(new BorderLayout());
        worstMovesPanel = new JPanel(new BorderLayout());
        aboutPanel = new JPanel(new BorderLayout());

        initializeBorders();
        initializeLayout();
        initializeInputPanel();
        initializeInfoPanels();
        initializeMoveTable(bestMovesPanel, bestMovesModel);
        initializeMoveTable(worstMovesPanel, worstMovesModel);
    }

    private void initializeBorders() {
        resultPanel.setBorder(BorderFactory.createTitledBorder("Position Result"));
        sidePanel.setBorder(BorderFactory.createTitledBorder("Side to Move"));
        bestMovesPanel.setBorder(BorderFactory.createTitledBorder("Three Best Moves"));
        worstMovesPanel.setBorder(BorderFactory.createTitledBorder("Three Worst Moves"));
        aboutPanel.setBorder(BorderFactory.createTitledBorder("About"));
    }

    private void initializeLayout() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        JPanel analysisPanel = new JPanel(new BorderLayout(10, 10));
        JPanel infoPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        JPanel movesPanel = new JPanel(new GridLayout(2, 1, 0, 10));

        infoPanel.add(resultPanel);
        infoPanel.add(sidePanel);

        movesPanel.add(bestMovesPanel);
        movesPanel.add(worstMovesPanel);

        analysisPanel.add(infoPanel, BorderLayout.NORTH);

        JPanel movesContainer = new JPanel(new BorderLayout());
        movesContainer.add(movesPanel, BorderLayout.NORTH);
        analysisPanel.add(movesContainer, BorderLayout.CENTER);

        centerPanel.add(chessPanel, BorderLayout.WEST);
        centerPanel.add(analysisPanel, BorderLayout.CENTER);

        add(inputPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(aboutPanel, BorderLayout.SOUTH);
    }

    private void initializeInputPanel() {
        inputPanel.setLayout(new BorderLayout(15, 0));

        JLabel fenLabel = new JLabel("FEN:");
        fenLabel.setFont(fenLabel.getFont().deriveFont(Font.BOLD));

        loadButton.setBackground(new Color(192, 192, 192));
        loadButton.setForeground(Color.BLACK);
        loadButton.setFocusPainted(false);

        lichessButton.setText("<html><u>Open on Lichess ↗</u></html>");
        lichessButton.setForeground(new Color(0, 0, 128));
        lichessButton.setBorderPainted(false);
        lichessButton.setContentAreaFilled(false);
        lichessButton.setFocusPainted(false);
        lichessButton.setOpaque(false);
        lichessButton.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));

        buttons.add(loadButton);
        buttons.add(lichessButton);

        inputPanel.add(fenLabel, BorderLayout.WEST);
        inputPanel.add(fenField, BorderLayout.CENTER);
        inputPanel.add(buttons, BorderLayout.EAST);

        inputPanel.setBorder(
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        );

        lichessButton.addActionListener(e -> {
            try {
                String fen = fenField.getText().trim().replace(' ', '_');

                Desktop.getDesktop().browse(
                        new URI("https://lichess.org/analysis/standard/" + fen + "?color=white")
                );
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        loadButton.addActionListener(e -> {
            try {
                String fen = fenField.getText().trim();

                Board board = FENConversion.FENToBoard(fen);
                app.loadBoard(board);

                resultLabel.setText(result(fen));
                sideLabel.setText(sideToMove(fen));

                if (result(fen).startsWith("Win")) {
                    resultLabel.setBackground(new Color(210, 232, 190));
                } else if (result(fen).startsWith("Loss")) {
                    resultLabel.setBackground(new Color(240, 190, 190));
                } else {
                    resultLabel.setBackground(new Color(230, 230, 230));
                }

                updateMoveTable(bestMovesModel, threeMoves(fen, true));
                updateMoveTable(worstMovesModel, threeMoves(fen, false));
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid FEN!");
            }
        });
    }

    private void initializeInfoPanels() {
        resultLabel.setFont(new Font("Times New Roman", Font.BOLD, 24));
        resultLabel.setOpaque(true);
        resultLabel.setBackground(new Color(210, 232, 190));
        resultLabel.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        resultLabel.setPreferredSize(new Dimension(0, 45));

        sideLabel.setFont(new Font("Times New Roman", Font.BOLD, 24));
        sideLabel.setOpaque(true);
        sideLabel.setBackground(new Color(238, 238, 238));
        sideLabel.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        sideLabel.setPreferredSize(new Dimension(0, 45));

        resultPanel.add(resultLabel, BorderLayout.CENTER);
        sidePanel.add(sideLabel, BorderLayout.CENTER);
    }

    private void initializeMoveTable(JPanel panel, DefaultTableModel model) {
    JTable table = new JTable(model) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    table.setFont(new Font("Times New Roman", Font.PLAIN, 18));
    table.setRowHeight(26);
    table.setBackground(new Color(238, 238, 238));
    table.setGridColor(new Color(160, 160, 160));
    table.setShowGrid(true);
    table.setFocusable(false);
    table.setRowSelectionAllowed(false);
    table.getTableHeader().setReorderingAllowed(false);

    // cell
    DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer();
    cellRenderer.setBorder(
            BorderFactory.createEmptyBorder(0, 10, 0, 10)
    );
    table.setDefaultRenderer(Object.class, cellRenderer);

    // header
    DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer();

    headerRenderer.setBackground(new Color(192, 192, 192));
    headerRenderer.setFont(new Font("Times New Roman", Font.BOLD, 18));
    headerRenderer.setHorizontalAlignment(SwingConstants.LEFT);
    headerRenderer.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createRaisedBevelBorder(),
            BorderFactory.createEmptyBorder(0, 10, 0, 10)
    ));

    table.getTableHeader().setDefaultRenderer(headerRenderer);
    table.getTableHeader().setPreferredSize(new Dimension(0, 28));

    // no scrollbars
    JPanel tableContainer = new JPanel(new BorderLayout());

    tableContainer.add(table.getTableHeader(), BorderLayout.NORTH);
    tableContainer.add(table, BorderLayout.CENTER);
    tableContainer.setBorder(BorderFactory.createLineBorder(Color.GRAY));

    JPanel wrapper = new JPanel(new BorderLayout());
    wrapper.setBorder(BorderFactory.createEmptyBorder(10, 30, 15, 30));
    wrapper.add(tableContainer, BorderLayout.CENTER);

    panel.add(wrapper, BorderLayout.NORTH);
}

    private void updateMoveTable(DefaultTableModel model, List<String> moves) {
        model.setRowCount(0);

        for (String move : moves) {
            String[] parts = move.trim().split("\\s+", 2);

            model.addRow(new Object[]{
                    parts[0],
                    parts.length > 1 ? parts[1] : ""
            });
        }
    }
}
