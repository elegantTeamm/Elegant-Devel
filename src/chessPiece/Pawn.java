package chessPiece;

import java.awt.Image;

import game.Board;

// 폰
public class Pawn extends Piece {
	boolean firstMove = true;   // 처음엔 2칸 이동 가능

	public Pawn(int team, int row, int col, Image image) {
		super(team, row, col, image);
	}

	@Override
	public boolean[][] getMoves(Board board){
		boolean[][] moves = new boolean[16][16];
		return moves;
		
		//이동 방향 :백(+), 흑 (-)
		//int direction = 1;  

		
		 
		
	}
}
 