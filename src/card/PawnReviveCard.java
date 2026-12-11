package card;

import game.GameManager;
import game.Player;

// 폰 심폐소생술
public class PawnReviveCard extends BaseCard {

	public PawnReviveCard() {
		super("폰 심폐소생술", NORMAL, false);
	}

	@Override
	public boolean isReady() { return false; }   // 구현하면 이 줄 지우기

	@Override
	public void use(GameManager gm, Player player) {
		// TODO: 폰 심폐소생술 효과
	}
}
