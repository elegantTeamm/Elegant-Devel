package chessPiece;
import java.awt.Image;
import game.Board;

// 비숍
public class Bishop extends Piece {

	public Bishop(int team, int row, int col, Image image) {
		super(team, row, col, image);
	}

	@Override
	public boolean[][] getMoves(Board board) {
		boolean[][] moves = new boolean[BOARD_SIZE][BOARD_SIZE];

		// 앞 방향: 백 (-1) 흑(1) - 마리오네트는 반대
		int dir = 1;
		if (team == WHITE) {
			dir = -1;
		}
		if (isReverse) {
			dir = -dir;
		}
		// 대각선 4방향: 왼쪽 위, 오른쪽 위, 왼쪽 아래, 오른쪽 아래
		int[] dr = { -1, -1, 1, 1 };
		int[] dc = { -1, 1, -1, 1 };

		for (int d = 0; d < 4; d++) {
			// 총파업이면 앞쪽으로 가는 방향은 건너뜀
			if (noForward && dr[d] == dir) {
				continue;
			}
			int r = row + dr[d];
			int c = col + dc[d];
			// 판 안에 있는 동안 한 칸씩 계속 감
			while (inBoard(r, c)) {
				// 성벽이면 더 못 감
				if (board.isWall(r, c)) {
					break;
				}
				Piece other = board.getPiece(r, c);

				if (other == null) {
					moves[r][c] = true;          // 빈 칸: 갈 수 있고 계속 감
				} else {
					if (isEnemy(other)) {
						moves[r][c] = true;      // 적이면 잡을 수 있음
					}
					break;                       // 말을 만나면 멈춤
				}
				r += dr[d];
				c += dc[d];  
			}
		}

		return moves;
	}
}