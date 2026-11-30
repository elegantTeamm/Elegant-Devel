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
		// TODO: 비숍 이동 규칙
		return moves;
	}
}
