package card;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import chessPiece.Pawn;
import chessPiece.Piece;
import game.Board;
import game.GameManager;
import game.Player;

// 폰이 가출했어요: 자신의 폰 하나를 랜덤으로 제거
public class PawnRunawayCard extends BaseCard {

	public PawnRunawayCard() {
		super("폰이 가출했어요", DANGER, true);
	}

	@Override
	public void use(GameManager gm, Player player) {
		Board board = gm.getBoard();

		// 내 말 중에서 폰만 모은다
		List<Piece> pawns = new ArrayList<>();
		for (Piece p : board.getPieces(player.getTeam())) {
			if (p instanceof Pawn) {
				pawns.add(p);
			}
		}

		// 폰이 없으면 아무 일도 없음
		if (pawns.size() == 0) {
			return;
		}

		Random random = new Random();
		Piece target = pawns.get(random.nextInt(pawns.size()));
		board.removePiece(target.getRow(), target.getCol());
	}
}