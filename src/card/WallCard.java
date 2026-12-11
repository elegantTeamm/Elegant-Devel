package card;

import game.Board;
import game.GameManager;
import game.Player;

// 성벽: 가로로 이어진 빈 칸 3개를 지정한다. 2턴 동안 말이 들어가거나 지나갈 수 없다.
public class WallCard extends BaseCard {

	public WallCard() {
		super("성벽", RARE, false);
	}

	@Override
	public int getTargetType() {
		return TARGET_EMPTY_CELL;
	}

	// 클릭한 칸이 맨 왼쪽: 오른쪽 두 칸까지 모두 판 안이고, 말/성벽/카드 칸이 없어야 함
	@Override
	public boolean canTarget(GameManager gm, Player player, int r, int c) {
		if (c + 2 > 15) {
			return false;
		}
		Board board = gm.getBoard();
		for (int i = 0; i < 3; i++) {
			if (board.getPiece(r, c + i) != null) {
				return false;
			}
			if (board.isWall(r, c + i)) {
				return false;
			}
			if (board.isCardCell(r, c + i)) {
				return false;
			}
		}
		return true;
	}

	@Override
	public void useOn(GameManager gm, Player player, int r, int c) {
		for (int i = 0; i < 3; i++) {
			gm.getBoard().setWall(r, c + i, 2);
		}
	}
}