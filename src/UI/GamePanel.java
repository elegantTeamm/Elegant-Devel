package UI;

import java.awt.event.*;
import javax.swing.*;

public class GamePanel extends JPanel {
	GameFrame win;

	public GamePanel(GameFrame win) {
		this.win = win;
		setLayout(null);

		setFocusable(true);
		addKeyListener(new KeyAdapter() {
			public void keyPressed(KeyEvent e) {
				if (e.getKeyChar() == ' ') {
					win.change("start");
				}
			}
		});
	}
}