package card;

import game.GameManager;
import game.Player;

// 잠깐만요 화장실 좀
public class SkipTurnCard extends BaseCard {

	public SkipTurnCard() {
		super("잠깐만요 화장실 좀", EPIC, false);
	}

	@Override
	public void use(GameManager gm, Player player) {
		// TODO: 잠깐만요 화장실 좀 효과
	}
}
