package com.eventmanagement.gui.components;

import javax.swing.*;
import java.awt.*;

public class CustomDialog extends JDialog {
    public CustomDialog(Frame parent, String title, boolean modal) {
        super(parent, title, modal);
        setSize(500, 400);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        // Set icon (if available)
        // setIconImage(...);
    }
}
