package card;

import game.GameManager;
import game.Player;

// 벼락출세
public class PromotionCard extends BaseCard {

	public PromotionCard() {
		super("벼락출세", RARE, false);
	}

	@Override
	public boolean isReady() { return false; }   // 구현하면 이 줄 지우기

	@Override
	public void use(GameManager gm, Player player) {
		// TODO: 벼락출세 효과
	}
}
