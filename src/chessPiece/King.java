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
		// TODO: 킹 이동 규칙
		return moves;
	}
}
