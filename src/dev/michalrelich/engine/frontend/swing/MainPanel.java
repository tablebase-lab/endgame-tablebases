package dev.michalrelich.engine.frontend.swing;

import dev.michalrelich.engine.boardconversions.FENConversion;
import dev.michalrelich.engine.frontend.Board;

import javax.swing.*;
import java.awt.*;
import java.net.URI;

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
        analysisPanel.add(movesPanel, BorderLayout.CENTER);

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
                Board board = FENConversion.FENToBoard(
                        fenField.getText().trim()
                );

                app.loadBoard(board);

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(
                        this,
                        "Invalid FEN position!",
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });
    }
}
