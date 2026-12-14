package card;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import chessPiece.King;
import chessPiece.Piece;
import chessPiece.Queen;
import game.GameManager;
import game.Player;

// 총파업: 자신의 말 중 랜덤 하나는 게임 종료까지 전진 불가 (퀸, 킹 제외)
public class BurnoutCard extends BaseCard {

	public BurnoutCard() {
		super("총파업", FATAL, true);
	}

	@Override
	public void use(GameManager gm, Player player) {

		// 내 말 중에서 퀸, 킹과 이미 총파업 중인 말을 뺀 말만 모은다
		List<Piece> candidates = new ArrayList<>();
		for (Piece p : gm.getBoard().getPieces(player.getTeam())) {
			if (!(p instanceof King) && !(p instanceof Queen) && !p.isNoForward()) {
				candidates.add(p);
			}
		}

		// 대상이 없으면 아무 일도 없음
		if (candidates.size() == 0) {
			return;
		}

		Random random = new Random();
		Piece target = candidates.get(random.nextInt(candidates.size()));
		target.setNoForward(true);
	}
}