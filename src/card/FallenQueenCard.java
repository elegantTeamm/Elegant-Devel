package card;

import java.awt.Image;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import UI.Images;
import chessPiece.Pawn;
import chessPiece.Piece;
import chessPiece.Queen;
import chessPiece.Rook;
import game.Board;
import game.GameManager;
import game.Player;

// 몰락한 여왕: 자신의 퀸이 그 자리에서 폰으로 강등된다. 퀸이 없으면 룩 하나가 강등된다.
public class FallenQueenCard extends BaseCard {

	public FallenQueenCard() {
		super("몰락한 여왕", DESPAIR, true);
	}

	@Override
	public void use(GameManager gm, Player player) {
		Board board = gm.getBoard();
		int team = player.getTeam();

		// 1. 강등될 말 찾기: 퀸이 있으면 퀸
		Piece target = null;
		for (Piece p : board.getPieces(team)) {
			if (p instanceof Queen) {
				target = p;
				break;
			}
		}

		// 2. 퀸이 없으면 룩 중 하나 (랜덤)
		if (target == null) {
			List<Piece> rooks = new ArrayList<>();
			for (Piece p : board.getPieces(team)) {
				if (p instanceof Rook) {
					rooks.add(p);
				}
			}
			if (rooks.size() == 0) {
				return;                     // 퀸도 룩도 없으면 아무 일도 없음
			}
			Random random = new Random();
			target = rooks.get(random.nextInt(rooks.size()));
		}

		// 3. 그 자리에 폰을 새로 놓는다
		int r = target.getRow();
		int c = target.getCol();
		Image image = Images.piece("pawn", team);

		board.removePiece(r, c);
		Pawn pawn = new Pawn(team, r, c, image);
		pawn.setNoPromotion(true);   // 강등된 폰은 승급하지 않는다
		board.setPiece(pawn, r, c);
	}
}