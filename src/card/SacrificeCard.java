package card;

import chessPiece.King;
import chessPiece.Piece;
import chessPiece.Queen;
import chessPiece.Rook;
import game.GameManager;
import game.Player;

// 물귀신 작전: 내 말 하나를 희생하고, 상대의 룩 또는 퀸 하나를 즉시 제거한다.
public class SacrificeCard extends BaseCard {

	public SacrificeCard() {
		super("물귀신 작전", EPIC, true);
	}

	@Override
	public int getTargetType() {
		return TARGET_OWN_PIECE;
	}

	@Override
	public boolean isTwoStep() {
		return true;
	}

	// 1번째: 희생할 내 말 (킹 제외). 판에 상대 룩/퀸이 있어야 함
	@Override
	public boolean canTarget(GameManager gm, Player player, int r, int c) {
		Piece p = gm.getBoard().getPiece(r, c);
		if (p == null || p.getTeam() != player.getTeam() || p instanceof King) {
			return false;
		}
		for (int i = 0; i < 16; i++) {
			for (int j = 0; j < 16; j++) {
				if (isEnemyRookOrQueen(gm, player, i, j)) {
					return true;
				}
			}
		}
		return false;
	}

	// 2번째: 상대 룩 또는 퀸
	@Override
	public boolean canTarget2(GameManager gm, Player player, int r1, int c1, int r2, int c2) {
		return isEnemyRookOrQueen(gm, player, r2, c2);
	}

	private boolean isEnemyRookOrQueen(GameManager gm, Player player, int r, int c) {
		Piece p = gm.getBoard().getPiece(r, c);
		if (p == null || p.getTeam() == player.getTeam()) {
			return false;
		}
		return p instanceof Rook || p instanceof Queen;
	}

	@Override
	public void useOn2(GameManager gm, Player player, int r1, int c1, int r2, int c2) {
		gm.getBoard().removePiece(r1, c1);   // 희생
		Piece target = gm.getBoard().getPiece(r2, c2);
		if (target.hasShield()) {
			target.setShield(false);         // 천사의 가호: 공격을 한 번 막고 방어막만 사라진다
		} else {
			gm.getBoard().removePiece(r2, c2);   // 상대 룩/퀸 제거
		}
	}
}