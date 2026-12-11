package card;

import game.GameManager;
import game.Player;

// 마리오네트
public class BetrayalCard extends BaseCard {

	public BetrayalCard() {
		super("마리오네트", FATAL, true);
	}

	@Override
	public boolean isReady() { return false; }   // 구현하면 이 줄 지우기

	@Override
	public void use(GameManager gm, Player player) {
		// TODO: 마리오네트 효과
	}
}
