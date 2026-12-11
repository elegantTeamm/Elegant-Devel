package card;

import chessPiece.Pawn;
import chessPiece.Piece;
import game.GameManager;
import game.Player;
import UI.Images;

// 마리오네트: 상대가 자신의 폰 하나를 골라, 그 폰이 뽑은 사람의 말이 된다.
// 여기서 player 는 "고르는 사람(상대)" 이다.
public class BetrayalCard extends BaseCard {

	public BetrayalCard() {
		super("마리오네트", FATAL, true);
	}

	@Override
	public boolean isOpponentPick() {
		return true;
	}

	@Override
	public int getTargetType() {
		return TARGET_OWN_PIECE;   // 고르는 사람 기준으로 자기 말
	}

	// 고르는 사람의 폰이어야 함
	@Override
	public boolean canTarget(GameManager gm, Player player, int r, int c) {
		Piece p = gm.getBoard().getPiece(r, c);
		if (p == null) {
			return false;
		}
		return p instanceof Pawn && p.getTeam() == player.getTeam();
	}

	@Override
	public void useOn(GameManager gm, Player player, int r, int c) {
		int newTeam = gm.getOpponent(player).getTeam();   // 뽑은 사람 팀
		// 상대의 폰이 내 폰이 된다. 새 주인의 일반 폰처럼 움직인다
		Pawn pawn = new Pawn(newTeam, r, c, Images.piece("pawn", newTeam));
		pawn.setPuppet(true);
		gm.getBoard().setPiece(pawn, r, c);
	}
}