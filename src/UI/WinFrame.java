package UI;

import java.awt.Component;

import javax.swing.JFrame;

import chessPiece.Piece;

// 게임이 끝나면 따로 뜨는 승리 창 (JFrame). 이긴 팀 색의 승리 그림을 보여준다.
// 창의 닫기(X) 버튼으로 닫는다.
public class WinFrame extends JFrame {
	public static final int DRAW = -1;   // 무승부일 때 winner 값

	public WinFrame(int winner) {
		super(winner == DRAW ? "무승부" : winner == Piece.WHITE ? "백팀 승리!" : "흑팀 승리!");
		setContentPane(new WinPanel(winner));
		pack();
		setResizable(false);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
	}

	// owner(게임 화면) 가운데에 창을 띄운다
	public void open(Component owner) {
		setLocationRelativeTo(owner);
		setAlwaysOnTop(true);   // 게임 창을 눌러도 뒤로 숨지 않게
		setVisible(true);
	}
}
