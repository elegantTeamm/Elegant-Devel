package card;

import game.GameManager;
import game.Player;

// 폰이 가출했어요
public class PawnRunawayCard extends BaseCard {

	public PawnRunawayCard() {
		super("폰이 가출했어요", DANGER, true);
	}

	@Override
	public void use(GameManager gm, Player player) {
		// TODO: 폰이 가출했어요 효과
	}
}
