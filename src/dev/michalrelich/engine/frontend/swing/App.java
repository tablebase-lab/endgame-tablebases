package dev.michalrelich.engine.frontend.swing;

import dev.michalrelich.engine.frontend.Board;
import dev.michalrelich.engine.frontend.Piece;

import javax.swing.*;
import javax.swing.event.InternalFrameAdapter;
import javax.swing.event.InternalFrameEvent;
import javax.swing.plaf.FontUIResource;
import java.awt.*;
import java.awt.event.WindowEvent;
import java.beans.PropertyVetoException;

public class App {

    private final ChessPanel panel = new ChessPanel();

    public void launch() {

        try {
            UIManager.setLookAndFeel("com.sun.java.swing.plaf.windows.WindowsClassicLookAndFeel");
        } catch (Exception e) {
            e.printStackTrace();
        }

        FontUIResource font = new FontUIResource(
                "Times New Roman", Font.PLAIN, 18
        );

        for (Object key : UIManager.getDefaults().keySet()) {
            if (UIManager.get(key) instanceof Font) {
                UIManager.put(key, font);
            }
        }

        UIManager.put("InternalFrame.titleFont",
                new FontUIResource("Times New Roman", Font.BOLD, 14));

        UIManager.put("TitledBorder.font",
                new FontUIResource("Arial", Font.BOLD, 16));

        UIManager.put("TableHeader.font",
                new FontUIResource("Times New Roman", Font.BOLD, 16));

        Color titleColor = new Color(0, 0, 128);

        UIManager.put("InternalFrame.activeTitleBackground", titleColor);
        UIManager.put("InternalFrame.activeTitleGradient", titleColor);
        UIManager.put("InternalFrame.activeTitleForeground", Color.WHITE);

        UIManager.put("InternalFrame.inactiveTitleBackground", titleColor);
        UIManager.put("InternalFrame.inactiveTitleGradient", titleColor);
        UIManager.put("InternalFrame.inactiveTitleForeground", Color.WHITE);

        UIManager.put("Panel.background", new Color(192, 192, 192));

        JInternalFrame internal = new JInternalFrame(" Chess Endgame Tablebase",
                true, true, true, true);

        internal.setContentPane(new MainPanel(panel, this));
        internal.setFrameIcon(new ImageIcon(
                getClass().getResource("/dev/michalrelich/engine/frontend/resources/icon.png")));
        internal.setVisible(true);

        try {
            internal.setSelected(true);
        } catch (java.beans.PropertyVetoException e) {
            e.printStackTrace();
        }

        JFrame frame = new JFrame();
        frame.setUndecorated(true);
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setContentPane(internal);
        frame.pack();
        frame.setResizable(true);
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.setVisible(true);

        internal.setDefaultCloseOperation(
                WindowConstants.DO_NOTHING_ON_CLOSE
        );

        internal.addInternalFrameListener(new InternalFrameAdapter() {
            @Override
            public void internalFrameClosing(InternalFrameEvent e) {
                frame.dispatchEvent(
                        new WindowEvent(frame, WindowEvent.WINDOW_CLOSING)
                );
            }
        });

        // minimize and maximize buttons
        internal.addVetoableChangeListener(e -> {

            switch (e.getPropertyName()) {

                case JInternalFrame.IS_ICON_PROPERTY:
                    frame.setState(JFrame.ICONIFIED);
                    break;

                case JInternalFrame.IS_MAXIMUM_PROPERTY:
                    frame.setExtendedState(
                            frame.getExtendedState() == JFrame.MAXIMIZED_BOTH
                                    ? JFrame.NORMAL
                                    : JFrame.MAXIMIZED_BOTH
                    );
                    break;

                default:
                    return;
            }

            throw new PropertyVetoException("Handled by JFrame", e);
        });
    }

    public void loadPiece(Piece piece, int position) {
        panel.loadPiece(piece, position);
    }

    public void loadBoard(Board board) {
    panel.clearBoard();

    var map = board.getBoard();

    for (var entry : map.entrySet()) {
        Piece key = entry.getKey();
        entry.getValue().forEach(p -> loadPiece(key, p));
    }

    panel.repaint();
}
}
