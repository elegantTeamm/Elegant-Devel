package chessPiece;

import java.awt.Image;

import game.Board;

// 룩
public class Rook extends Piece {

	public Rook(int team, int row, int col, Image image) {
		super(team, row, col, image);
	}

	@Override
	public boolean[][] getMoves(Board board) {
		boolean[][] moves = new boolean[BOARD_SIZE][BOARD_SIZE];
		// TODO: 룩 이동 규칙
		return moves;
	}
}
