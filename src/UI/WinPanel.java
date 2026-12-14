package UI;

import java.awt.*;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import chessPiece.Piece;

// 승리 그림 패널. 이긴 팀 색의 승리 그림(백: 금색 / 흑: 보라색)을 꽉 채워 그린다.
// WinFrame 창 안에 들어간다.
public class WinPanel extends JPanel {
	public static final int VIEW_W = 800;   // 원본 2392x1792 (4:3)
	public static final int VIEW_H = 600;

	private final Image image;

	public WinPanel(int winner) {
		setPreferredSize(new Dimension(VIEW_W, VIEW_H));
		// 무승부: 승리 그림과 같은 방식으로 tie.png. 읽기에 실패하면 글자로
		if (winner == WinFrame.DRAW && Images.get("images/tie.png").getWidth(null) > 0) {
			image = Images.icon("images/tie.png", VIEW_W, VIEW_H).getImage();
			return;
		}
		if (winner == WinFrame.DRAW) {
			image = null;
			setLayout(new BorderLayout());
			JLabel label = new JLabel("무승부", SwingConstants.CENTER);
			label.setFont(Fonts.get(Font.BOLD, 96));
			add(label, BorderLayout.CENTER);
			return;
		}
		String path = (winner == Piece.WHITE) ? "images/win_white.jpg" : "images/win_black.jpg";
		image = Images.icon(path, VIEW_W, VIEW_H).getImage();   // 미리 창 크기로 줄여 둔다
	}

	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);
		if (image != null) g.drawImage(image, 0, 0, getWidth(), getHeight(), this);
	}
}
