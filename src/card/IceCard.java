package card;

import game.GameManager;
import game.Player;

// 얼음!
public class IceCard extends BaseCard {

	public IceCard() {
		super("얼음!", NORMAL, false);
	}

	@Override
	public void use(GameManager gm, Player player) {
		// TODO: 얼음! 효과
	}
}
