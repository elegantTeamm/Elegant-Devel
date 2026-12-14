package UI;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Image;

import javax.swing.ImageIcon;
import javax.swing.JPanel;

// 체크메이트 배너: 연한 회색 반투명 배경 위에 체크메이트 로고를 가운데에 그린다
public class CheckmateBanner extends JPanel {
	static final int LOGO_W = 560;   // 로고 가로 크기

	Image logo;

	public CheckmateBanner() {
		setOpaque(false);   // 반투명 배경은 직접 그린다
		logo = new ImageIcon("images/checkmate_logo.png").getImage();
	}

	public void paintComponent(Graphics g) {
		super.paintComponent(g);

		// 반투명 배경
		g.setColor(new Color(200, 200, 200, 130));
		g.fillRect(0, 0, getWidth(), getHeight());

		// 로고 (비율 유지)
		int imgW = logo.getWidth(this);
		int imgH = logo.getHeight(this);
		if (imgW <= 0 || imgH <= 0) {
			return;
		}
		int w = LOGO_W;
		int h = imgH * w / imgW;
		int x = (getWidth() - w) / 2;
		int y = (getHeight() - h) / 2;
		g.drawImage(logo, x, y, w, h, this);
	}
}
