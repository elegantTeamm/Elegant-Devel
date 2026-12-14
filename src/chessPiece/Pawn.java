package chessPiece;

import java.awt.Image;

import game.Board;

// 폰
public class Pawn extends Piece {
	private boolean noPromotion = false;   // 몰락한 여왕으로 만든 폰: 끝줄에서도 승급 안 함

	public Pawn(int team, int row, int col, Image image) {
		super(team, row, col, image);
	}

	public boolean isNoPromotion() { return noPromotion; }
	public void setNoPromotion(boolean noPromotion) { this.noPromotion = noPromotion; }

	@Override
	public boolean[][] getMoves(Board board) {
		boolean[][] moves = new boolean[16][16];

		// 이동 방향: 백은 (-1), 흑(1)
		int dir = 1;
		if (team == WHITE) {
			dir = -1;
		}
		if (isReverse) {          
			dir = -dir;
		}
		
		// 마리오네트면 반대
		int r = row + dir;        // 앞 1칸의 행
		int r2 = row + dir * 2;   // 앞 2칸의 행

		// 1. 앞으로 가기 (총파업이면 전진 불가)
		if (noForward == false && inBoard(r, col)) {
			if (board.getPiece(r, col) == null && !board.isWall(r, col)) {
				moves[r][col] = true;                 // 1칸

				if (inBoard(r2, col)) {
					if (board.getPiece(r2, col) == null && !board.isWall(r2, col)) {
						moves[r2][col] = true;        // 2칸
					}
				}
			}
		}

		// 2. 대각선에 적이 있으면 잡기
		if (inBoard(r, col - 1) && isEnemy(board.getPiece(r, col - 1))) {
			moves[r][col - 1] = true;
		}
		if (inBoard(r, col + 1) && isEnemy(board.getPiece(r, col + 1))) {
			moves[r][col + 1] = true;
		}

		return moves;
	}
}
