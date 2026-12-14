package card;

import chessPiece.King;
import chessPiece.Piece;
import game.GameManager;
import game.Player;

// 땅울림: 지정한 행 하나에 있는 상대의 말을 전부 제거한다. (킹은 제외)
public class EarthquakeCard extends BaseCard {

	public EarthquakeCard() {
		super("땅울림", LEGENDARY, false);
	}

	@Override
	public int getTargetType() {
		return TARGET_ROW;
	}

	// 그 행에 지울 수 있는 상대 말이 하나라도 있으면, 그 행의 모든 칸을 대상으로 표시
	@Override
	public boolean canTarget(GameManager gm, Player player, int r, int c) {
		for (int col = 0; col < 16; col++) {
			Piece p = gm.getBoard().getPiece(r, col);
			if (p != null && p.getTeam() != player.getTeam() && !(p instanceof King)) {
				return true;
			}
		}
		return false;
	}

	@Override
	public void useOn(GameManager gm, Player player, int r, int c) {
		for (int col = 0; col < 16; col++) {
			Piece p = gm.getBoard().getPiece(r, col);
			if (p != null && p.getTeam() != player.getTeam() && !(p instanceof King)) {
				if (p.hasShield()) {
					p.setShield(false);   // 천사의 가호: 공격을 한 번 막고 방어막만 사라진다
				} else {
					gm.getBoard().removePiece(r, col);
				}
			}
		}
	}
}