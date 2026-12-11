package chessPiece;

import java.awt.Image;

import game.Board;

// 나이트
public class Knight extends Piece {

	public Knight(int team, int row, int col, Image image) {
		super(team, row, col, image);
	}

	@Override
	public boolean[][] getMoves(Board board) {
		boolean[][] moves = new boolean[BOARD_SIZE][BOARD_SIZE];

		//백 (-1이 앞) 흑은 1이 앞
		int dir = 1;
		if (team == WHITE) {
			dir = -1;
		}
		if (isReverse) {
			dir = -dir; 
		}
		// L자 8방향(행/열)변화
		int[] dr = { -2, -2, -1, -1, 1, 1, 2, 2 };
		int[] dc = { -1, 1, -2, 2, -2, 2, -1, 1 };

		for (int d = 0; d < 8; d++) {
			// 총파업이면 앞쪽으로 가는 칸은 건너뜀
			if (noForward && dr[d] * dir > 0) {
				continue;
			}
			int r = row + dr[d];
			int c = col + dc[d];
			// 판 밖이면 건너뜀
			if (!inBoard(r, c)) {
				continue;
			}
			// 도착 칸이 성벽이면 못 감 (중간 칸은 뛰어넘으니 상관없음)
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