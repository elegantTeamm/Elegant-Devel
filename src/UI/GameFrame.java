package UI;

import javax.swing.*;

import game.Bgm;
import game.SoundManager;

public class GameFrame extends JFrame {
	StartPanel spanel;
	MainPanel gpanel;

	public GameFrame() {
		setTitle("뽑아라! 체스왕!");
		setSize(1080,720);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setResizable(false);

		SoundManager.loadAll(); // 효과음 미리 불러오기

		spanel = new StartPanel(this);
		gpanel = new MainPanel(this);
		setContentPane(spanel);
		setVisible(true);
		spanel.requestFocus();
		SoundManager.playBgm(Bgm.START);
	}

	void change(String panelName) {
		if (panelName.equals("start")) {
			setContentPane(spanel);
			spanel.requestFocus();
			SoundManager.playBgm(Bgm.START);
		} else if (panelName.equals("game")) {
			setContentPane(gpanel);
			gpanel.requestFocus();
			SoundManager.playBgm(Bgm.GAME);
		}
		revalidate();
		repaint();
	}

	public static void main(String[] args) {
		new GameFrame();
	}
}