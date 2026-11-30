package card;

import game.GameManager;
import game.Player;

// 물귀신 작전
public class SacrificeCard extends BaseCard {

	public SacrificeCard() {
		super("물귀신 작전", EPIC, false);
	}

	@Override
	public void use(GameManager gm, Player player) {
		// TODO: 물귀신 작전 효과
	}
}
