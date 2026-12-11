package card;

import game.GameManager;
import game.Player;

// 천사의 가호
public class ShieldCard extends BaseCard {

	public ShieldCard() {
		super("천사의 가호", EPIC, false);
	}

	@Override
	public boolean isReady() { return false; }   // 구현하면 이 줄 지우기

	@Override
	public void use(GameManager gm, Player player) {
		// TODO: 천사의 가호 효과
	}
}
