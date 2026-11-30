package card;

import game.GameManager;
import game.Player;

// 몰락한 여왕
public class FallenQueenCard extends BaseCard {

	public FallenQueenCard() {
		super("몰락한 여왕", DESPAIR, true);
	}

	@Override
	public void use(GameManager gm, Player player) {
		// TODO: 몰락한 여왕 효과
	}
}
