package UI;

import javax.swing.*;

public class GameFrame extends JFrame {
	StartPanel spanel;
	GamePanel gpanel;

	public GameFrame() {
		setTitle("뽑아라! 체스왕!");
		setSize(1080, 720);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setResizable(false);

		spanel = new StartPanel(this);
		gpanel = new GamePanel(this);
		setContentPane(spanel);
		setVisible(true);
		spanel.requestFocus();
	}

	void change(String panelName) {
		if (panelName.equals("start")) {
			setContentPane(spanel);
			spanel.requestFocus();
		} else if (panelName.equals("game")) {
			setContentPane(gpanel);
			gpanel.requestFocus();
		}
		revalidate();
		repaint();
	}

	public static void main(String[] args) {
		new GameFrame();
	}
}