package UI;

import javax.swing.*;

import game.Bgm;
import game.SoundManager;

public class GameFrame extends JFrame {
	StartPanel spanel;
	MainPanel gpanel;
	ExplainPanel epanel;   // 게임 방법 화면
	RecordPanel rpanel;    // 전적 화면

	// 스페이스바로 화면을 바꿀 수 있는지
	// 시작 화면에서 스페이스바 -> 게임 화면으로 가면서 false (게임 중에는 스페이스바 무시)
	// 승리 창을 닫으면 gameEnd() 로 true -> 시작 화면에서 다시 스페이스바로 새 게임
	private boolean spaceEnabled = true;

	public GameFrame() {
		setTitle("뽑아라! 체스왕!");
		setSize(1080,720);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setResizable(false);

		SoundManager.loadAll(); // 효과음 미리 불러오기

		spanel = new StartPanel(this);
		gpanel = new MainPanel(this);
		epanel = new ExplainPanel(this);
		rpanel = new RecordPanel(this);
		setContentPane(spanel);
		setVisible(true);
		spanel.requestFocus();
		SoundManager.playBgm(Bgm.START);
	}

	void change(String panelName) {
		if (panelName.equals("start")) {
			setContentPane(spanel);
			spanel.requestFocus();
			SoundManager.playBgm(Bgm.START);
		} else if (panelName.equals("game")) {
			setContentPane(gpanel);
			gpanel.requestFocus();
			SoundManager.playBgm(Bgm.GAME);
		} else if (panelName.equals("explain")) {
			setContentPane(epanel);   // 배경음악은 시작 화면 곡 그대로
		} else if (panelName.equals("record")) {
			rpanel.refresh();         // 파일을 다시 읽어서 최신 기록으로
			setContentPane(rpanel);
		}
		revalidate();
		repaint();
	}

	public boolean isSpaceEnabled() {
		return spaceEnabled;
	}

	public void setSpaceEnabled(boolean enabled) {
		spaceEnabled = enabled;
	}

	// 게임이 끝났을 때 호출: 시작 화면에서 스페이스바로 새 게임을 시작할 수 있게 한다
	public void gameEnd() {
		setSpaceEnabled(true);
	}

	public static void main(String[] args) {
		new GameFrame();
	}
}