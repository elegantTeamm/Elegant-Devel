package card;

import chessPiece.King;
import chessPiece.Piece;
import chessPiece.Queen;
import game.GameManager;
import game.Player;

// 천사의 가호: 내 말 하나(킹, 퀸 제외)에 방어막을 건다. 공격 1회를 막는다.
public class ShieldCard extends BaseCard {

	public ShieldCard() {
		super("천사의 가호", EPIC, false);
	}

	@Override
	public int getTargetType() {
		return TARGET_OWN_PIECE;
	}

	@Override
	public boolean canTarget(GameManager gm, Player player, int r, int c) {
		Piece p = gm.getBoard().getPiece(r, c);
		if (p == null) {
			return false;
		}
		if (p.getTeam() != player.getTeam()) {
			return false;
		}
		if (p instanceof King || p instanceof Queen) {
			return false;
		}
		if (p.hasShield() || p.isIce() || p.isPawnOnly() || p.isReverse()) {
			return false;
		}
		return true;
	}

	@Override
	public void useOn(GameManager gm, Player player, int r, int c) {
		Piece p = gm.getBoard().getPiece(r, c);
		p.setShield(true);
	}
}