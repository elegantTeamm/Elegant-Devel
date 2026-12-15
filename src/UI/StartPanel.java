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

		// 게임 방법 버튼: 키 입력(스페이스바)을 가로채지 않게 포커스를 받지 않는다
		JButton explain = new GameButton("게임 방법");   // 남색+금색 테두리 버튼
		explain.setFont(Fonts.get(Font.BOLD, 18));
		explain.setFocusable(false);
		explain.setBounds(900, 610, 150, 44);
		explain.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				win.change("explain");
			}
		});
		add(explain);

		// 전적 보기 버튼: 게임 방법 버튼 바로 위
		JButton record = new GameButton("전적 보기");
		record.setFont(Fonts.get(Font.BOLD, 18));
		record.setFocusable(false);
		record.setBounds(900, 556, 150, 44);
		record.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				win.change("record");
			}
		});
		add(record);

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