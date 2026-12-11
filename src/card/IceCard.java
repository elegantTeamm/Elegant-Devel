package card;

import chessPiece.King;
import chessPiece.Piece;
import chessPiece.Queen;
import game.GameManager;
import game.Player;

// 얼음!: 다음 턴에 지정한 상대의 말 1개를 움직이지 못하게 한다. (퀸, 킹 제외)
public class IceCard extends BaseCard {

	public IceCard() {
		super("얼음!", NORMAL, false);
	}

	@Override
	public int getTargetType() {
		return TARGET_ENEMY_PIECE;
	}

	// 클릭한 칸에 상대 말이 있고, 퀸/킹이 아니어야 함
	@Override
	public boolean canTarget(GameManager gm, Player player, int r, int c) {
		Piece p = gm.getBoard().getPiece(r, c);
		if (p == null) {
			return false;
		}
		if (p.getTeam() == player.getTeam()) {
			return false;
		}
		if (p instanceof King || p instanceof Queen) {
			return false;
		}
		return true;
	}

	@Override
	public void useOn(GameManager gm, Player player, int r, int c) {
		Piece p = gm.getBoard().getPiece(r, c);
		p.setIceTurns(1);   // 상대의 다음 턴 동안 얼음 (그 턴이 끝나면 풀림)
	}
}