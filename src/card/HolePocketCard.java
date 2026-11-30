package card;

import game.GameManager;
import game.Player;

// 구멍 난 주머니
public class HolePocketCard extends BaseCard {

	public HolePocketCard() {
		super("구멍 난 주머니", DANGER, true);
	}

	@Override
	public void use(GameManager gm, Player player) {
		// TODO: 구멍 난 주머니 효과
	}
}
