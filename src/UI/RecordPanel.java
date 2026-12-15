package UI;

import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import javax.swing.*;

import game.RecordFile;

// 전적 화면. 시작 화면의 "전적 보기" 버튼으로 들어오고, "돌아가기"로 시작 화면에 돌아간다.
// 들어올 때마다 record.txt 를 다시 읽어서 보여준다.
public class RecordPanel extends JPanel {
	static final int RECENT = 10;   // 최근 몇 판까지 보여줄지

	GameFrame win;
	ImageIcon backIcon;
	JLabel summary;                          // 총 판 수, 승패 수
	JLabel[] recent = new JLabel[RECENT];    // 최근 기록 한 줄씩

	public RecordPanel(GameFrame win) {
		this.win = win;
		setLayout(null);

		backIcon = new ImageIcon("images/startimage.png");   // 시작 화면과 같은 배경

		// 제목
		JLabel title = new JLabel("전적 기록", SwingConstants.CENTER);
		title.setFont(Fonts.get(Font.BOLD, 40));
		title.setForeground(Color.WHITE);
		title.setBounds(0, 60, 1080, 60);
		add(title);

		// 승패 요약
		summary = new JLabel("", SwingConstants.CENTER);
		summary.setFont(Fonts.get(Font.BOLD, 22));
		summary.setForeground(new Color(255, 230, 120));
		summary.setBounds(0, 140, 1080, 34);
		add(summary);

		// 최근 기록 소제목
		JLabel sub = new JLabel("[ 최근 " + RECENT + "판 ]", SwingConstants.CENTER);
		sub.setFont(Fonts.get(Font.BOLD, 22));
		sub.setForeground(new Color(255, 196, 50));
		sub.setBounds(0, 200, 1080, 30);
		add(sub);

		// 최근 기록 줄 (글자는 refresh 에서 채운다)
		for (int i = 0; i < RECENT; i++) {
			recent[i] = new JLabel("", SwingConstants.CENTER);
			recent[i].setFont(Fonts.get(Font.PLAIN, 17));
			recent[i].setForeground(Color.WHITE);
			recent[i].setBounds(0, 240 + i * 30, 1080, 26);
			add(recent[i]);
		}

		// 돌아가기 버튼: 키 입력을 가로채지 않게 포커스를 받지 않는다
		JButton back = new GameButton("돌아가기");
		back.setFont(Fonts.get(Font.BOLD, 18));
		back.setFocusable(false);
		back.setBounds(465, 560, 150, 44);
		back.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				RecordPanel.this.win.change("start");
			}
		});
		add(back);
	}

	// 파일을 다시 읽어서 화면 글자를 바꾼다
	void refresh() {
		ArrayList<String> lines = RecordFile.load();

		// 결과별 개수 세기
		int white = 0, black = 0, draw = 0;
		for (int i = 0; i < lines.size(); i++) {
			String result = resultOf(lines.get(i));
			if (result.equals("백팀 승리")) white++;
			else if (result.equals("흑팀 승리")) black++;
			else if (result.equals("무승부")) draw++;
		}
		summary.setText("총 " + lines.size() + "판    백팀 승리 " + white + "    흑팀 승리 " + black + "    무승부 " + draw);

		// 최근 기록: 파일 끝(가장 최근)부터 위에서 아래로
		for (int i = 0; i < RECENT; i++) {
			int idx = lines.size() - 1 - i;
			if (idx >= 0) {
				String line = lines.get(idx);
				recent[i].setText(dateOf(line) + "      " + resultOf(line));
			} else {
				recent[i].setText("");
			}
		}
		if (lines.size() == 0) recent[0].setText("아직 기록이 없습니다. 한 판 해 보세요!");
	}

	// "날짜,결과" 에서 날짜 부분
	String dateOf(String line) {
		int comma = line.indexOf(',');
		return comma < 0 ? "" : line.substring(0, comma);
	}

	// "날짜,결과" 에서 결과 부분
	String resultOf(String line) {
		int comma = line.indexOf(',');
		return comma < 0 ? line : line.substring(comma + 1);
	}

	public void paintComponent(Graphics g) {
		super.paintComponent(g);
		g.drawImage(backIcon.getImage(), 0, 0, getWidth(), getHeight(), this);
		// 글이 잘 보이게 어두운 반투명 상자
		g.setColor(new Color(0, 0, 0, 215));
		g.fillRoundRect(110, 40, 860, 590, 30, 30);
	}
}
