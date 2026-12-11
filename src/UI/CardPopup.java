package UI;

import java.awt.Component;
import java.awt.Window;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

import card.Card;

// 뽑은 카드를 보여주는 새 창 (게임 창과 따로 뜨는 두 번째 JFrame)
// 창의 닫기(X) 버튼으로만 닫힌다. 뒤집기 연출이 끝나기 전에는 닫히지 않는다.
public class CardPopup extends JFrame {
	private final CardView view;
	private final Runnable onClose;   // X로 닫았을 때 할 일 (보관함에 넣기, 턴 넘기기 등)
	private Component returnFocus;    // 닫은 뒤 키보드 입력을 돌려줄 곳 (게임 화면)

	// flip = true 이면 뒷면부터 뒤집는 연출, false 이면 앞면을 바로 보여준다
	public CardPopup(Card card, String caption, boolean flip, Runnable onClose) {
		super(flip ? "카드 획득!" : "보관 카드");
		this.onClose = onClose;

		view = new CardView(card, caption, flip);
		setContentPane(view);
		pack();
		setResizable(false);

		// X 버튼: 연출이 끝났을 때만 닫는다
		setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
		addWindowListener(new WindowAdapter() {
			public void windowClosing(WindowEvent e) {
				if (view.isFinished()) closeByUser();
			}
		});
	}

	// owner(게임 화면) 가운데에 창을 띄운다
	public void open(Component owner) {
		returnFocus = owner;
		setLocationRelativeTo(owner);
		setAlwaysOnTop(true);   // 게임 창을 눌러도 뒤로 숨지 않게
		setVisible(true);
	}

	// 사용자가 X로 닫음: 창 닫고 onClose 실행
	private void closeByUser() {
		closeSilently();
		if (onClose != null) onClose.run();
	}

	// onClose 없이 창만 닫기 (새 게임을 시작할 때 등)
	public void closeSilently() {
		view.stop();
		dispose();
		if (returnFocus != null) {
			Window w = SwingUtilities.getWindowAncestor(returnFocus);
			if (w != null) w.toFront();
			returnFocus.requestFocusInWindow();
		}
	}

	CardView getView() { return view; }
}
