package chessPiece;
import java.awt.Image;
import game.Board;

// 킹
public class King extends Piece {

	public King(int team, int row, int col, Image image) {
		super(team, row, col, image);
	}

	@Override
	public boolean[][] getMoves(Board board) {
		boolean[][] moves = new boolean[BOARD_SIZE][BOARD_SIZE];

		// 8방향 (행 변화, 열 변화)
		int[] dr = { -1, 1, 0, 0, -1, -1, 1, 1 };
		int[] dc = { 0, 0, -1, 1, -1, 1, -1, 1 };

		for (int d = 0; d < 8; d++) {
			int r = row + dr[d]; 
			int c = col + dc[d];

			// 판 밖이면 건너뜀
			if (!inBoard(r, c)) {
				continue;
			}

			// 성벽이면 못 감
			if (board.isWall(r, c)) {
				continue;
			}

			Piece other = board.getPiece(r, c);

			if (other == null) {
				moves[r][c] = true;          // 빈 칸
			} else if (isEnemy(other)) {
				moves[r][c] = true;          // 적이면 잡을 수 있음
			}                                // 아군이면 못 감
		}

		return moves;
	}
}