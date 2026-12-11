package card;

import chessPiece.King;
import chessPiece.Piece;
import game.GameManager;
import game.Player;

// 범인은 너야: 상대 말 하나(킹 제외)를 3턴 동안 폰처럼만 움직이게 한다.
public class DemoteCard extends BaseCard {

	public DemoteCard() {
		super("범인은 너야", RARE, false);   // 등급 상수 이름은 기존 카드와 똑같이 맞추세요
	}

	@Override
	public int getTargetType() {
		return TARGET_ENEMY_PIECE;
	}

	// 상대 말이고, 킹이 아니고, 이미 폰처럼만 움직이는 중이 아니어야 함
	@Override
	public boolean canTarget(GameManager gm, Player player, int r, int c) {
		Piece p = gm.getBoard().getPiece(r, c);
		if (p == null) {
			return false;
		}
		if (p.getTeam() == player.getTeam()) {
			return false;
		}
		if (p instanceof King) {
			return false;
		}
		if (p.isPawnOnly()) {
			return false;
		}
		return true;
	}

	@Override
	public void useOn(GameManager gm, Player player, int r, int c) {
		Piece p = gm.getBoard().getPiece(r, c);
		p.setPawnOnlyTurns(3);
	}
}