package UI;

import java.awt.*;

import javax.swing.*;

import chessPiece.Piece;

// 승리 표시. 따로 화면을 바꾸지 않고 게임 화면(MainPanel) 위에 덮어서 보여준다.
// 체크메이트 로고 + "OO 승리!" + 이긴 팀 마스코트 + 스페이스바 안내
public class WinPanel extends JPanel {
	JLabel logo;
	JLabel mascot;
	JLabel title;
	JLabel hint;

	public WinPanel(int winner) {
		setLayout(null);
		setOpaque(false);

		// 체크메이트 로고 (원본 1672x941)
		logo = new JLabel(Images.icon("images/checkmate_logo.png", 620, 349));
		logo.setBounds(230, 30, 620, 349);
		add(logo);

		boolean white = (winner == Piece.WHITE);
		title = new JLabel(white ? "백 승리!" : "흑 승리!", SwingConstants.CENTER);
		title.setFont(Fonts.get(Font.BOLD, 52));
		title.setForeground(white ? new Color(30, 90, 200) : new Color(120, 40, 170));
		title.setBounds(240, 400, 600, 70);
		add(title);

		hint = new JLabel("스페이스바를 누르면 시작 화면으로 돌아갑니다", SwingConstants.CENTER);
		hint.setFont(Fonts.get(Font.BOLD, 17));
		hint.setForeground(new Color(70, 70, 100));
		hint.setBounds(290, 480, 500, 30);
		add(hint);

		// 이긴 팀 마스코트 (원본 952x1275), 오른쪽 아래
		String path = white ? "images/mascot_male.png" : "images/mascot_female.png";
		mascot = new JLabel(Images.icon(Images.withoutWhiteBackground(path), 250, 335));
		mascot.setBounds(810, 340, 250, 335);
		add(mascot);

		// 뒤의 체스판이 클릭되지 않게 마우스 입력을 여기서 받는다
		addMouseListener(new java.awt.event.MouseAdapter() {});
	}

	public void paintComponent(Graphics g) {
		super.paintComponent(g);
		// 게임 화면 전체를 어둡게
		g.setColor(new Color(0, 0, 0, 150));
		g.fillRect(0, 0, getWidth(), getHeight());
		// 글자 뒤 밝은 판
		g.setColor(new Color(255, 255, 255, 225));
		g.fillRoundRect(240, 390, 600, 135, 30, 30);
	}
}
