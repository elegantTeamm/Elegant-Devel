package card;

import game.GameManager;
import game.Player;

// 무인도 표류
public class CastawayCard extends BaseCard {

	public CastawayCard() {
		super("무인도 표류", DANGER, true);
	}

	@Override
	public void use(GameManager gm, Player player) {
		// TODO: 무인도 표류 효과
	}
}
