package card;

import chessPiece.Piece;
import game.GameManager;
import game.Player;

// 살금살금 한 칸: 내 말 1개를 방향 상관없이 1칸 이동한다. (빈 칸으로만)
public class SneakStepCard extends BaseCard {

	public SneakStepCard() {
		super("살금살금 한 칸", NORMAL, true);
	}

	@Override
	public int getTargetType() {
		return TARGET_OWN_PIECE;
	}

	@Override
	public boolean isTwoStep() {
		return true;
	}

	// 1번째: 내 말이고, 갈 수 있는 빈 칸이 하나라도 있어야 함
	@Override
	public boolean canTarget(GameManager gm, Player player, int r, int c) {
		Piece p = gm.getBoard().getPiece(r, c);
		if (p == null || p.getTeam() != player.getTeam()) {
			return false;
		}
		if (p.isIce()) {   // 얼음이면 카드로도 이동 불가
			return false;
		}
		for (int dr = -1; dr <= 1; dr++) {
			for (int dc = -1; dc <= 1; dc++) {
				if (canTarget2(gm, player, r, c, r + dr, c + dc)) {
					return true;
				}
			}
		}
		return false;
	}

	// 2번째: 바로 옆 8칸 중 판 안의 빈 칸 (성벽, 숨은 발판 칸 제외)
	@Override
	public boolean canTarget2(GameManager gm, Player player, int r1, int c1, int r2, int c2) {
		if (r1 == r2 && c1 == c2) {
			return false;
		}
		if (Math.abs(r1 - r2) > 1 || Math.abs(c1 - c2) > 1) {
			return false;
		}
		if (r2 < 0 || r2 > 15 || c2 < 0 || c2 > 15) {
			return false;
		}
		if (gm.getBoard().getPiece(r2, c2) != null) {
			return false;
		}
		if (gm.getBoard().isWall(r2, c2) || gm.getBoard().isCardCell(r2, c2)) {
			return false;
		}
		return true;
	}

	@Override
	public void useOn2(GameManager gm, Player player, int r1, int c1, int r2, int c2) {
		Piece p = gm.getBoard().getPiece(r1, c1);
		gm.getBoard().move(p, r2, c2);
	}
}