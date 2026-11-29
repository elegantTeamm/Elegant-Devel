package UI;
import java.awt.Image;
import java.awt.event.*;
import javax.swing.*;
import java.awt.*;

public class StartPanel extends JPanel {
	GameFrame win;
	ImageIcon backIcon;

	public StartPanel(GameFrame win) {
		this.win = win;
		setLayout(null);


		backIcon = new ImageIcon("images/startimage.png");

		//로고이미지위치
		int logoW =600, logoH =400;
		ImageIcon icon = new ImageIcon("images/chess_king_logo.png");
		Image scaled = icon.getImage().getScaledInstance(logoW, logoH, Image.SCALE_SMOOTH);
		JLabel logo = new JLabel(new ImageIcon(scaled));
		logo.setBounds(((1280 - logoW) / 2)-100, -70, logoW, logoH);
		add(logo);

		setFocusable(true);
		addKeyListener(new KeyAdapter() {
			public void keyPressed(KeyEvent e) {
				if (e.getKeyChar() == ' ') {
					win.change("game");
				}
			}
		});
     //스페이스바 안내문 위치
		int noticeW=800, noticeH=600;
		ImageIcon Notice_spacebar = new ImageIcon("images/space.png");
		Image scaled2 = Notice_spacebar.getImage().getScaledInstance(noticeW,noticeH,Image.SCALE_SMOOTH);
		JLabel notice = new JLabel(new ImageIcon(scaled2));
		notice.setBounds(140,80,800,600);
		add(notice);
	}

	public void paintComponent(Graphics g) {
		super.paintComponent(g);
		g.drawImage(backIcon.getImage(),0,0, getWidth(),getHeight(), this);
	}
}