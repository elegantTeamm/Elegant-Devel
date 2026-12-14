package UI;

import java.awt.*;

import javax.swing.JPanel;

import chessPiece.Piece;

// 승리 그림 패널. 이긴 팀 색의 승리 그림(백: 금색 / 흑: 보라색)을 꽉 채워 그린다.
// WinFrame 창 안에 들어간다.
public class WinPanel extends JPanel {
	public static final int VIEW_W = 800;   // 원본 2392x1792 (4:3)
	public static final int VIEW_H = 600;

	private final Image image;

	public WinPanel(int winner) {
		String path = (winner == Piece.WHITE) ? "images/win_white.jpg" : "images/win_black.jpg";
		image = Images.icon(path, VIEW_W, VIEW_H).getImage();   // 미리 창 크기로 줄여 둔다
		setPreferredSize(new Dimension(VIEW_W, VIEW_H));
	}

	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);
		g.drawImage(image, 0, 0, getWidth(), getHeight(), this);
	}
}
