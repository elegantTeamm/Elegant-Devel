package game;

import chessPiece.Piece;

// 체스판 데이터 (말 위치, 카드 칸, 성벽)
public class Board {
	Piece[][] pieces = new Piece[Piece.BOARD_SIZE][Piece.BOARD_SIZE];

	public Piece getPiece(int r, int c) {
		return pieces[r][c];
	}
}
