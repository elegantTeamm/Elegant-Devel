package card;

import game.GameManager;
import game.Player;

// 범인은 너야
public class DemoteCard extends BaseCard {

	public DemoteCard() {
		super("범인은 너야", RARE, false);
	}

	@Override
	public void use(GameManager gm, Player player) {
		// TODO: 범인은 너야 효과
	}
}
