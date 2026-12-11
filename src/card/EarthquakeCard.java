package card;

import game.GameManager;
import game.Player;

// 땅울림
public class EarthquakeCard extends BaseCard {

	public EarthquakeCard() {
		super("땅울림", LEGENDARY, false);
	}

	@Override
	public boolean isReady() { return false; }   // 구현하면 이 줄 지우기

	@Override
	public void use(GameManager gm, Player player) {
		// TODO: 땅울림 효과
	}
}
