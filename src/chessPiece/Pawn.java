package chessPiece;

import java.awt.Image;

import game.Board;

// 폰
public class Pawn extends Piece {

	public Pawn(int team, int row, int col, Image image) {
		super(team, row, col, image);
	}

	@Override
	public boolean[][] getMoves(Board board) {
		boolean[][] moves = new boolean[BOARD_SIZE][BOARD_SIZE];
		// TODO: 폰 이동 규칙
		return moves;
	}
}
