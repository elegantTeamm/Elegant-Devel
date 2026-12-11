package card;

import game.GameManager;
import game.Player;

// 살금살금 한 칸
public class SneakStepCard extends BaseCard {

	public SneakStepCard() {
		super("살금살금 한 칸", NORMAL, false);
	}

	@Override
	public boolean isReady() { return false; }   // 구현하면 이 줄 지우기

	@Override
	public void use(GameManager gm, Player player) {
		// TODO: 살금살금 한 칸 효과
	}
}
