package card;

import game.GameManager;
import game.Player;

// 성벽
public class WallCard extends BaseCard {

	public WallCard() {
		super("성벽", RARE, false);
	}

	@Override
	public boolean isReady() { return false; }   // 구현하면 이 줄 지우기

	@Override
	public void use(GameManager gm, Player player) {
		// TODO: 성벽 효과
	}
}
