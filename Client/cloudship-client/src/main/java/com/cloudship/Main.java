
package com.cloudship;

import com.cloudship.gui.CloudShipFrame;
import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            CloudShipFrame frame = new CloudShipFrame();

            frame.setVisible(true);
        });
    }
}
