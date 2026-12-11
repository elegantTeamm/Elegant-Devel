package UI;
import java.awt.Image;
import java.awt.event.*;
import javax.swing.*;
import java.awt.*;

import game.Sound;
import game.SoundManager;

public class StartPanel extends JPanel {
	GameFrame win;
	ImageIcon backIcon;

	public StartPanel(GameFrame win) {
		this.win = win;
		setLayout(null);


		backIcon = new ImageIcon("images/startimage.png");

		//로고이미지위치
		int logoW = 1080 / 2, logoH =720 / 2;
		ImageIcon icon = new ImageIcon("images/chess_king_logo.png");
		Image scaled = icon.getImage().getScaledInstance(logoW + 100, logoH + 100, Image.SCALE_SMOOTH);
		JLabel logo = new JLabel(new ImageIcon(scaled));
		logo.setBounds(logoW / 2, -30, logoW, logoH);
		add(logo);

		setFocusable(true);
		addKeyListener(new KeyAdapter() {
			public void keyPressed(KeyEvent e) {
				// 스페이스바가 켜져 있을 때만 게임 시작. 시작하면 끈다 (게임 중 스페이스바 무시)
				if (e.getKeyChar() == ' ' && win.isSpaceEnabled()) {
					win.setSpaceEnabled(false);
					SoundManager.play(Sound.GAME_START);
					win.change("game");
				}
			}
		});
     //스페이스바 안내문 위치
		int noticeW=1080, noticeH=720;
		ImageIcon Notice_spacebar = new ImageIcon("images/space.png");
		Image scaled2 = Notice_spacebar.getImage().getScaledInstance(noticeW,noticeH,Image.SCALE_SMOOTH);
		JLabel notice = new JLabel(new ImageIcon(scaled2));
		notice.setBounds(0,-30,noticeW,noticeH);
		add(notice);
	}

	public void paintComponent(Graphics g) {
		super.paintComponent(g);
		g.drawImage(backIcon.getImage(),0,0, getWidth(),getHeight(), this);
	}
}