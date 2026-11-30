package card;

import game.GameManager;
import game.Player;

// 총파업
public class BurnoutCard extends BaseCard {

	public BurnoutCard() {
		super("총파업", FATAL, true);
	}

	@Override
	public void use(GameManager gm, Player player) {
		// TODO: 총파업 효과
	}
}
