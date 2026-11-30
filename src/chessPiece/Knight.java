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
		// TODO: 나이트 이동 규칙
		return moves;
	}
}
