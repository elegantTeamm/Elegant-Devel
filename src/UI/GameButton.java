package UI;

import java.awt.*;
import java.awt.event.*;
import javax.swing.JButton;

// 게임 분위기 버튼: 남색 둥근 사각형 + 금색 테두리 + 흰 글자
// 마우스를 올리면 밝게, 누르는 동안은 어둡게 바뀐다.
public class GameButton extends JButton {
	static final Color BASE = new Color(20, 50, 120);     // 기본 남색
	static final Color HOVER = new Color(40, 80, 170);    // 마우스를 올렸을 때
	static final Color PRESS = new Color(10, 30, 80);     // 누르는 동안
	static final Color GOLD = new Color(255, 196, 50);    // 테두리
	static final int ARC = 18;                            // 모서리 둥글기
	static final int LINE = 3;                            // 테두리 두께

	boolean hover = false;
	boolean pressed = false;

	public GameButton(String text) {
		super(text);
		setFont(Fonts.get(Font.BOLD, 18));
		setForeground(Color.WHITE);
		setFocusable(false);            // 스페이스바 입력을 가로채지 않게
		setOpaque(false);
		setContentAreaFilled(false);    // 기본 버튼 모양 끄기
		setBorderPainted(false);
		setFocusPainted(false);

		addMouseListener(new MouseAdapter() {
			public void mouseEntered(MouseEvent e) {
				hover = true;
				repaint();
			}
			public void mouseExited(MouseEvent e) {
				hover = false;
				pressed = false;
				repaint();
			}
			public void mousePressed(MouseEvent e) {
				pressed = true;
				repaint();
			}
			public void mouseReleased(MouseEvent e) {
				pressed = false;
				repaint();
			}
		});
	}

	// 기본 그리기 대신 직접 그린다 (바탕 -> 테두리 -> 글자)
	protected void paintComponent(Graphics g) {
		Graphics2D g2 = (Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

		int w = getWidth();
		int h = getHeight();

		// 바탕
		if (pressed) {
			g2.setColor(PRESS);
		} else if (hover) {
			g2.setColor(HOVER);
		} else {
			g2.setColor(BASE);
		}
		g2.fillRoundRect(LINE / 2, LINE / 2, w - LINE, h - LINE, ARC, ARC);

		// 금색 테두리
		g2.setColor(GOLD);
		g2.setStroke(new BasicStroke(LINE));
		g2.drawRoundRect(LINE / 2, LINE / 2, w - LINE, h - LINE, ARC, ARC);

		// 가운데 글자
		g2.setFont(getFont());
		g2.setColor(getForeground());
		FontMetrics fm = g2.getFontMetrics();
		int x = (w - fm.stringWidth(getText())) / 2;
		int y = (h - fm.getHeight()) / 2 + fm.getAscent();
		g2.drawString(getText(), x, y);

		g2.dispose();
	}
}
