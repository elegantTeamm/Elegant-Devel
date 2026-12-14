package UI;

import java.awt.*;

import javax.swing.Icon;

// 말 그림을 가운데에 그리고, 오른쪽 아래에 개수(x1, x2 ...)를 작게 덧그리는 아이콘
public class CountIcon implements Icon {
	private final Icon piece;
	private final String text;
	private final int w, h;   // 보관함 칸 크기

	public CountIcon(Icon piece, int count, int w, int h) {
		this.piece = piece;
		this.text = "x" + count;
		this.w = w;
		this.h = h;
	}

	public int getIconWidth() { return w; }
	public int getIconHeight() { return h; }

	public void paintIcon(Component c, Graphics g0, int x, int y) {
		piece.paintIcon(c, g0, x + (w - piece.getIconWidth()) / 2, y + (h - piece.getIconHeight()) / 2);

		Graphics2D g = (Graphics2D) g0.create();
		g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
		g.setFont(Fonts.get(Font.BOLD, 11));
		int tx = x + w - g.getFontMetrics().stringWidth(text) - 4;
		int ty = y + h - 5;

		// 말이나 배경과 겹쳐도 읽히게 검은 테두리 + 흰 글자
		g.setColor(Color.BLACK);
		for (int dx = -1; dx <= 1; dx++)
			for (int dy = -1; dy <= 1; dy++)
				g.drawString(text, tx + dx, ty + dy);
		g.setColor(Color.WHITE);
		g.drawString(text, tx, ty);
		g.dispose();
	}
}
