package card;

import game.GameManager;
import game.Player;

// 무인도 표류: 다음 턴은 스킵한다. 단, 체크 상태라면 킹만 움직일 수 있다.
public class CastawayCard extends BaseCard {

	public CastawayCard() {
		super("무인도 표류", DANGER, true);
	}

	@Override
	public void use(GameManager gm, Player player) {
		gm.setCastaway(player.getTeam(), true);  // 내 다음 턴을 건너뜀
	}
}