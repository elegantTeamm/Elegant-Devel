package card;

import chessPiece.Knight;
import chessPiece.Pawn;
import chessPiece.Piece;
import game.GameManager;
import game.Player;
import UI.Images;

// 벼락출세: 내 폰 하나를 나이트로 승급시킨다. 승급한 말은 제자리에서 시작한다.
public class PromotionCard extends BaseCard {

	public PromotionCard() {
		super("벼락출세", RARE, false);
	}

	@Override
	public int getTargetType() {
		return TARGET_OWN_PIECE;
	}

	// 내 폰이어야 함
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
		int team = player.getTeam();
		Knight knight = new Knight(team, r, c, Images.piece("knight", team));
		gm.getBoard().setPiece(knight, r, c);
	}
}