package com.eventmanagement.gui.components;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;

public class CustomTable extends JTable {
    public CustomTable() {
        // Set some custom properties
        setRowHeight(30);
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        setFont(new Font("Arial", Font.PLAIN, 14));

        // Center align for all cells
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        setDefaultRenderer(Object.class, centerRenderer);

        // Header customization
        getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        getTableHeader().setBackground(new Color(0, 102, 204));
        getTableHeader().setForeground(Color.WHITE);
    }
}
