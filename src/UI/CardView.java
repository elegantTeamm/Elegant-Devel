package UI;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;

import javax.swing.JPanel;
import javax.swing.Timer;

import card.Card;
import game.Sound;
import game.SoundManager;

// 카드 한 장을 그리는 패널 (CardPopup 창 안에 들어간다)
// 뽑기 연출: 등급 뒷면 -> 뒤집기 -> 앞면
public class CardView extends JPanel {
	public static final int VIEW_W = 420;   // 창 안쪽 크기
	public static final int VIEW_H = 600;

	public static final int CARD_W = 330;   // 앞면 그림 글자가 읽히도록 크게 (원본 1086x1448, 3:4)
	public static final int CARD_H = 440;

	private static final int BACK_SHOW_MS = 600;  // 뒷면 보여주는 시간
	private static final int FLIP_MS = 350;       // 뒤집는 시간
	private static final int CORNER = 30;         // 카드 모서리 둥글기

	private final Card card;
	private final String caption;    // 카드 아래 안내 글
	private final Image backImage;
	private final Image frontImage;

	private boolean showFront;
	private double scaleX = 1.0;      // 뒤집기 연출용 가로 비율
	private boolean finished = false; // 다 뒤집혀서 닫을 수 있는지
	private Timer timer;

	// flip = true 이면 뒷면부터 뒤집는 연출, false 이면 앞면을 바로 보여준다 (보관 카드 보기)
	public CardView(Card card, String caption, boolean flip) {
		this.card = card;
		this.caption = caption;
		// 큰 원본을 매번 줄여 그리지 않도록 카드 크기로 미리 줄여 둔다
		this.backImage = Images.icon(CardInfo.backImage(card.getGrade()), CARD_W, CARD_H).getImage();
		String front = CardInfo.frontImage(card);
		if (front != null) {
			this.frontImage = Images.icon(front, CARD_W, CARD_H).getImage();   // 완성된 앞면 그림
		} else {
			this.frontImage = renderFront(card, backImage);                    // 그림이 없으면 코드로 그린 앞면
		}

		setLayout(null);
		setPreferredSize(new Dimension(VIEW_W, VIEW_H));

		if (flip) {
			startFlip();
		} else {
			showFront = true;
			finished = true;
		}
	}

	private void startFlip() {
		showFront = false;
		SoundManager.play(Sound.CARD_FLIP);
		final long start = System.currentTimeMillis();
		timer = new Timer(15, new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				long t = System.currentTimeMillis() - start - BACK_SHOW_MS;
				if (t < 0) return;
				double p = Math.min(1.0, (double) t / FLIP_MS);
				scaleX = Math.abs(Math.cos(p * Math.PI)); // 1 -> 0 -> 1
				if (p >= 0.5 && !showFront) {
					showFront = true;
					SoundManager.play(Sound.ofGrade(card.getGrade()));
				}
				if (p >= 1.0) {
					scaleX = 1.0;
					finished = true;
					timer.stop();
				}
				repaint();
			}
		});
		timer.start();
	}

	// 테스트, 화면 캡처용: 연출을 건너뛰고 앞면으로
	void skipAnimation() {
		if (timer != null) timer.stop();
		showFront = true;
		scaleX = 1.0;
		finished = true;
		repaint();
	}

	boolean isFinished() { return finished; }

	// 창이 닫힐 때 연출 타이머 멈추기
	void stop() {
		if (timer != null) timer.stop();
	}

	@Override
	protected void paintComponent(Graphics g0) {
		Graphics2D g = (Graphics2D) g0.create();
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
		g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

		// 배경: 위에서 아래로 어두워지는 남색
		g.setPaint(new GradientPaint(0, 0, new Color(40, 40, 70), 0, getHeight(), new Color(12, 12, 24)));
		g.fillRect(0, 0, getWidth(), getHeight());

		int cx = getWidth() / 2;
		int cy = getHeight() / 2 - 30;

		// 앞면이 보이면 등급 색으로 빛나는 효과
		if (showFront) {
			Color c = CardInfo.gradeColor(card.getGrade());
			for (int i = 6; i >= 1; i--) {
				g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 18));
				int pad = i * 8;
				int w = (int) (CARD_W * scaleX) + pad * 2;
				g.fillRoundRect(cx - w / 2, cy - CARD_H / 2 - pad, w, CARD_H + pad * 2, 40, 40);
			}
		}

		// 카드 (가로 비율만 바꿔서 뒤집는 것처럼)
		int w = Math.max(1, (int) (CARD_W * scaleX));
		Image img = showFront ? frontImage : backImage;
		Shape oldClip = g.getClip();
		g.clip(new RoundRectangle2D.Float(cx - w / 2f, cy - CARD_H / 2f, w, CARD_H, Math.max(2, (int) (CORNER * scaleX)), CORNER));
		g.drawImage(img, cx - w / 2, cy - CARD_H / 2, w, CARD_H, null);
		g.setClip(oldClip);

		// 아래 안내 글
		if (finished) {
			g.setFont(Fonts.get(Font.BOLD, 18));
			drawCentered(g, caption, cx, cy + CARD_H / 2 + 38, Color.WHITE);
			g.setFont(Fonts.get(Font.PLAIN, 13));
			drawCentered(g, "창의 닫기(X) 버튼을 누르면 닫힙니다", cx, cy + CARD_H / 2 + 62, new Color(220, 220, 220));
		}
		g.dispose();
	}

	private static void drawCentered(Graphics2D g, String text, int cx, int y, Color color) {
		if (text == null || text.isEmpty()) return;
		FontMetrics fm = g.getFontMetrics();
		g.setColor(color);
		g.drawString(text, cx - fm.stringWidth(text) / 2, y);
	}

	// 카드 앞면 그리기: 등급 뒷면 위에 이름, 등급, 사용 방식, 효과 설명을 얹는다
	static BufferedImage renderFront(Card card, Image back) {
		BufferedImage img = new BufferedImage(CARD_W, CARD_H, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = img.createGraphics();
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
		g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

		g.setClip(new RoundRectangle2D.Float(0, 0, CARD_W, CARD_H, CORNER, CORNER)); // 사진의 검은 모서리 가리기
		g.drawImage(back, 0, 0, CARD_W, CARD_H, null);

		Color gc = CardInfo.gradeColor(card.getGrade());
		int cx = CARD_W / 2;

		// 글자 판 (반투명 어두운 판)
		g.setColor(new Color(15, 15, 30, 215));
		g.fillRoundRect(22, 40, CARD_W - 44, CARD_H - 80, 22, 22);
		g.setColor(gc);
		g.setStroke(new BasicStroke(2.5f));
		g.drawRoundRect(22, 40, CARD_W - 44, CARD_H - 80, 22, 22);

		// 등급 뱃지
		g.setFont(Fonts.get(Font.BOLD, 14));
		String grade = CardInfo.gradeName(card.getGrade()) + (CardInfo.isHarmful(card.getGrade()) ? " · 해로움" : " · 이로움");
		drawPill(g, grade, cx, 66, gc, Color.WHITE);

		// 이름
		g.setFont(fitFont(g, card.getName(), CARD_W - 64, 28, 18));
		drawCentered(g, card.getName(), cx, 118, Color.WHITE);

		// 구분선
		g.setColor(new Color(gc.getRed(), gc.getGreen(), gc.getBlue(), 160));
		g.fillRect(48, 136, CARD_W - 96, 2);

		// 효과 설명 (자동 줄바꿈)
		g.setFont(Fonts.get(Font.PLAIN, 15));
		g.setColor(new Color(235, 235, 245));
		drawWrapped(g, CardInfo.description(card), 44, 166, CARD_W - 88);

		// 사용 방식 뱃지 (아래)
		g.setFont(Fonts.get(Font.BOLD, 14));
		if (card.isNow()) drawPill(g, "즉시 발동", cx, CARD_H - 66, new Color(200, 60, 60), Color.WHITE);
		else drawPill(g, "보관 카드", cx, CARD_H - 66, new Color(60, 110, 200), Color.WHITE);

		g.dispose();
		return img;
	}

	private static Font fitFont(Graphics2D g, String text, int maxW, int size, int minSize) {
		Font f = Fonts.get(Font.BOLD, size);
		while (size > minSize && g.getFontMetrics(f).stringWidth(text) > maxW) {
			size--;
			f = Fonts.get(Font.BOLD, size);
		}
		return f;
	}

	private static void drawPill(Graphics2D g, String text, int cx, int cy, Color bg, Color fg) {
		FontMetrics fm = g.getFontMetrics();
		int w = fm.stringWidth(text) + 24, h = fm.getHeight() + 6;
		g.setColor(bg);
		g.fillRoundRect(cx - w / 2, cy - h / 2, w, h, h, h);
		g.setColor(fg);
		g.drawString(text, cx - fm.stringWidth(text) / 2, cy + fm.getAscent() / 2 - 2);
	}

	// 띄어쓰기 단위로 줄바꿈해서 가운데 정렬로 그린다 (단어 중간에서 끊기지 않게)
	private static void drawWrapped(Graphics2D g, String text, int x, int y, int width) {
		if (text == null || text.isEmpty()) return;
		FontMetrics fm = g.getFontMetrics();
		java.util.List<String> lines = new java.util.ArrayList<>();
		String line = "";
		for (String word : text.split(" ")) {
			String test = line.isEmpty() ? word : line + " " + word;
			if (fm.stringWidth(test) > width && !line.isEmpty()) {
				lines.add(line);
				line = word;
			} else {
				line = test;
			}
		}
		if (!line.isEmpty()) lines.add(line);

		int lineH = fm.getHeight() + 5;
		int cy = y + fm.getAscent();
		for (String l : lines) {
			g.drawString(l, x + (width - fm.stringWidth(l)) / 2, cy);
			cy += lineH;
		}
	}
}
