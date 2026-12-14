package card;

import java.util.ArrayList;
import java.util.List;

import chessPiece.Pawn;
import chessPiece.Piece;
import game.Board;
import game.GameManager;
import game.Player;

// 각개전투: 자신의 모든 폰을 한 칸 앞으로 전진한다 (앞 칸에 뭐가 있으면 못 감)
public class MarchCard extends BaseCard {

	public MarchCard() {
		super("각개전투", NORMAL, true);
	}

	@Override
	public void use(GameManager gm, Player player) {
		Board board = gm.getBoard();

		// 1. 앞 칸이 비어 있는 폰만 고른다 (움직이기 전의 판 기준)
		List<Piece> movers = new ArrayList<>();
		for (Piece p : board.getPieces(player.getTeam())) {
			if (!(p instanceof Pawn)) {
				continue;
			}
			if (p.isNoForward()) {            // 총파업이면 전진 불가
				continue;
			}
			if (p.isIce()) {                  // 얼음이면 이동 불가
				continue;
			}

			int r = p.getRow() + forwardDir(p);
			int c = p.getCol();

			if (board.isEmpty(r, c) && !board.isWall(r, c)) {
				movers.add(p);
			}
		}

		// 2. 고른 폰을 한 칸씩 앞으로
		for (Piece p : movers) {
			int r = p.getRow() + forwardDir(p);
			int c = p.getCol();

			// 두 폰이 같은 칸으로 가게 되는 경우를 대비해 한 번 더 확인
			if (board.isEmpty(r, c)) {
				board.move(p, r, c);
			}
		}
	}

	// 앞 방향: 백은 위(-1), 흑은 아래(+1), 마리오네트면 반대
	private int forwardDir(Piece p) {
		int dir = 1;
		if (p.getTeam() == Piece.WHITE) {
			dir = -1;
		}
		if (p.isReverse()) {
			dir = -dir;
		}
		return dir;
	}
}