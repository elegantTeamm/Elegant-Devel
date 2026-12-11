package card;

import game.GameManager;
import game.Player;

// 잠깐만요 화장실 좀: 상대방의 다음 턴을 건너뛴다.
// 단, 이 카드로 얻은 추가 턴에는 체크메이트를 할 수 없다.
public class SkipTurnCard extends BaseCard {

	public SkipTurnCard() {
		super("잠깐만요 화장실 좀", EPIC, false);
	}

	@Override
	public void use(GameManager gm, Player player) {
		int opponentTeam = gm.getOpponent(player).getTeam();
		gm.setSkipNext(opponentTeam, true);   // 상대의 다음 턴을 건너뜀
	}
}