package card;

import chessPiece.Pawn;
import chessPiece.Piece;
import game.GameManager;
import game.Player;

// 폰 심폐소생술: 잡힌 내 폰 하나를 처음 말이 놓이던 2x8 구역의 빈 칸에 되살린다.
public class PawnReviveCard extends BaseCard {

	public PawnReviveCard() {
		super("폰 심폐소생술", NORMAL, false);
	}

	@Override
	public int getTargetType() {
		return TARGET_EMPTY_CELL;
	}

	// 상대가 잡은 말 중에서 내 폰 하나를 찾는다 (없으면 null)
	private Piece findDeadPawn(GameManager gm, Player player) {
		Player opp = gm.getOpponent(player);
		for (int i = 0; i < opp.getCaptured().size(); i++) {
			Piece p = opp.getCaptured().get(i);
			if (p instanceof Pawn && p.getTeam() == player.getTeam()) {
				return p;
			}
		}
		return null;
	}

	// 내 시작 구역(2행 x 8열) 안의 빈 칸이고, 되살릴 폰이 있어야 함
	@Override
	public boolean canTarget(GameManager gm, Player player, int r, int c) {
		int top = 0;                       // 흑: 0~1행
		if (player.getTeam() == Piece.WHITE) {
			top = 14;                      // 백: 14~15행
		}
		if (r < top || r > top + 1) {
			return false;
		}
		if (c < 4 || c > 11) {
			return false;
		}
		if (gm.getBoard().getPiece(r, c) != null || gm.getBoard().isWall(r, c)) {
			return false;
		}
		return findDeadPawn(gm, player) != null;
	}

	@Override
	public void useOn(GameManager gm, Player player, int r, int c) {
		Piece dead = findDeadPawn(gm, player);
		gm.getOpponent(player).getCaptured().remove(dead);
		Pawn pawn = new Pawn(player.getTeam(), r, c, dead.getImage());
		gm.getBoard().setPiece(pawn, r, c);
	}
}