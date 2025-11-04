package com.gramswasthya.ui.custom;

import javax.swing.*;
import java.awt.*;

public class SegmentedButton extends JToggleButton { 

    public SegmentedButton(String text) {
        super(text);
        setFocusPainted(false);
        setContentAreaFilled(false);
        setFont(new Font("SF Pro Display", Font.PLAIN, 14));
        setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (getModel().isSelected()) {
            g2.setColor(new Color(100, 140, 255)); // Selected color
            setForeground(Color.WHITE);
        } else if (getModel().isRollover()) {
             g2.setColor(new Color(230, 230, 230)); // Hover color
             setForeground(Color.BLACK);
        }
         else {
            g2.setColor(new Color(250, 250, 250)); // Default color
            setForeground(Color.BLACK);
        }

        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
        
        super.paintComponent(g);
        g2.dispose();
    }
}