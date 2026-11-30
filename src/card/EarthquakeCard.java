package card;

import game.GameManager;
import game.Player;

// 땅울림
public class EarthquakeCard extends BaseCard {

	public EarthquakeCard() {
		super("땅울림", LEGENDARY, false);
	}

	@Override
	public void use(GameManager gm, Player player) {
		// TODO: 땅울림 효과
	}
}
