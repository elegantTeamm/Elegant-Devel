package UI;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

// 게임 방법 화면. 시작 화면의 "게임 방법" 버튼으로 들어오고, "돌아가기"로 시작 화면에 돌아간다.
public class ExplainPanel extends JPanel {
	// 설명 글: 고칠 때는 여기만 바꾸면 된다 (한 줄에 하나). 왼쪽 칸
	// "## " = 소제목(금색), "# " = 한마디 문구(노랑), 나머지 = 본문(흰색). 기호는 화면에 안 나온다
	static final String[] LINES = {
		"# 체스 실력만 믿고 있다간, 카드 한 장에 무너진다!",
		"",
		"## [ 1 ]  시작",
		"스페이스바를 꾹! 백이 먼저 칼을 뽑습니다.",
		"",
		"## [ 2 ]  이동",
		"내 말을 콕 누르면 갈 수 있는 칸이 파랗게 반짝!",
		"마음에 드는 칸을 또 콕 누르면 이동 끝.",
		"",
		"## [ 3 ]  카드 뽑기",
		"판 위에 숨은 카드 칸을 밟는 순간, 운명의 뽑기 시작!",
		"즉시 카드는 뽑자마자 펑! 발동됩니다.",
		"보관 카드는 최대 4장까지 주머니에 쏙 넣어 두고,",
		"내 차례에 꺼내 쓰세요. (턴은 안 써요. 이득!)",
		"",
		"## [ 4 ]  승리",
		"상대 킹을 체크메이트하면 당신이 체스왕!",
		"킹만 남거나 둘 수가 없으면 사이좋게 무승부.",
	};

	// 오른쪽 칸 설명 글
	static final String[] RIGHT_LINES = {
		"## [ 일반 체스와 다른 점 ]",
		"- 폰은 언제나 최대 2칸까지 씽씽 달립니다.",
		"- 끝줄에 도착한 폰은 룩으로 인생 역전!",
		"- 캐슬링, 앙파상? 그 자리는 카드가 접수했어요.",
		"",
		"## [ 주의 ]",
		"이로운 카드 80%, 해로운 카드 20%.",
		"운이 나쁘면 내 퀸이 폰이 될 수도 있습니다.",
		"",
		"# 전략 50%, 운 50%, 재미는 100%!",
	};

	GameFrame win;
	ImageIcon backIcon;

	public ExplainPanel(GameFrame win) {
		this.win = win;
		setLayout(null);

		backIcon = new ImageIcon("images/startimage.png");   // 시작 화면과 같은 배경

		// 제목
		JLabel title = new JLabel("게임 방법", SwingConstants.CENTER);
		title.setFont(Fonts.get(Font.BOLD, 40));
		title.setForeground(Color.WHITE);
		title.setBounds(0, 60, 1080, 60);
		add(title);

		// 설명 글: 한 줄에 JLabel 하나 (왼쪽 칸, 오른쪽 칸)
		addLines(LINES, 130);
		addLines(RIGHT_LINES, 585);

		// 돌아가기 버튼: 키 입력을 가로채지 않게 포커스를 받지 않는다
		JButton back = new GameButton("돌아가기");   // 남색+금색 테두리 버튼
		back.setFont(Fonts.get(Font.BOLD, 18));
		back.setFocusable(false);
		back.setBounds(465, 560, 150, 44);
		back.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				ExplainPanel.this.win.change("start");   // 시작 화면으로 (포커스도 다시 맞춘다)
			}
		});
		add(back);
	}

	// 글 줄들을 x 위치에 위에서부터 차례로 놓는다. 줄 앞 기호로 모양을 정한다
	void addLines(String[] lines, int x) {
		int y = 135;
		for (int i = 0; i < lines.length; i++) {
			String text = lines[i];
			if (text.isEmpty()) {          // 빈 줄: 조금만 띄운다
				y += 10;
				continue;
			}
			JLabel line = new JLabel();
			int h = 22;                     // 줄 높이
			if (text.startsWith("## ")) {   // 소제목: 크고 굵은 금색, 위 여백 조금 더
				text = text.substring(3);
				line.setFont(Fonts.get(Font.BOLD, 22));
				line.setForeground(new Color(255, 196, 50));
				y += 6;
				h = 28;
			} else if (text.startsWith("# ")) {   // 한마디 문구: 굵은 밝은 노랑
				text = text.substring(2);
				line.setFont(Fonts.get(Font.BOLD, 19));   // 왼쪽 칸 폭에 맞춘 크기
				line.setForeground(new Color(255, 230, 120));
				h = 28;
			} else {                        // 본문: 흰색
				line.setFont(Fonts.get(Font.PLAIN, 17));
				line.setForeground(Color.WHITE);
			}
			line.setText(text);
			line.setBounds(x, y, 460, h);
			add(line);
			y += h;
		}
	}

	public void paintComponent(Graphics g) {
		super.paintComponent(g);
		g.drawImage(backIcon.getImage(), 0, 0, getWidth(), getHeight(), this);
		// 글이 잘 보이게 어두운 반투명 상자
		g.setColor(new Color(0, 0, 0, 215));   // 배경 그림이 덜 비치게 진하게
		g.fillRoundRect(110, 40, 860, 590, 30, 30);
	}
}
