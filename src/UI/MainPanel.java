package UI;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import javax.swing.*;

import chessPiece.*;
import game.Board;
import game.Sound;
import game.SoundManager;

public class MainPanel extends JPanel {
	GameFrame win;

	// 체스판 위치/크기 (board.png 680x680을 0.9배로 축소해서 사용)
	static final int BOARD_X = 30;        // 체스판 이미지 x 위치 (왼쪽)
	static final int BOARD_Y = 40;        // 체스판 이미지 y 위치
	static final int BOARD_SIZE = 612;    // 체스판 이미지 전체 크기 (테두리 포함)
	static final int BOARD_BORDER = 18;   // 이미지 테두리 두께 (원본 20px * 0.9)
	static final int CELL_SIZE = 36;      // 칸 하나 크기 (원본 40px * 0.9)

	// 플레이어 패널 위치/크기 (체스판 오른쪽, 위: 백 / 아래: 흑)
	// 높이는 이미지 비율에 맞춰 PlayerPanelsetting에서 계산 (백 380x240, 흑 380x285)
	static final int PANEL_X = 670;
	static final int PANEL_W = 380;
	static final int WHITE_PANEL_Y = 30;
	static final int BLACK_PANEL_Y = 300;

	// 플레이어 판 사진 (원본 크기: 백 1579x996, 흑 1448x1086)
	static final String WHITE_PANEL_IMG = "images/whitePlayerPanel.png";
	static final String BLACK_PANEL_IMG = "images/blackPlayerPannel.png";

	// 원본 사진 기준 칸 위치 {x, y, 너비, 높이} -> 화면 크기에 맞게 비율로 줄여서 사용
	static final int[][] WHITE_CARD_RECT = {
		{548, 403, 197, 200}, {762, 403, 193, 200}, {973, 403, 192, 200}, {1180, 403, 192, 200} };
	static final int[][] WHITE_PIECE_RECT = {
		{550, 645, 142, 163}, {706, 645, 139, 163}, {860, 645, 135, 163}, {1008, 645, 140, 163}, {1160, 645, 142, 163} };
	static final int[][] BLACK_CARD_RECT = {
		{528, 455, 192, 195}, {737, 455, 188, 195}, {945, 455, 187, 195}, {1147, 455, 188, 195} };
	static final int[][] BLACK_PIECE_RECT = {
		{522, 693, 143, 165}, {678, 693, 140, 165}, {832, 693, 140, 165}, {988, 693, 142, 165}, {1145, 693, 145, 165} };

	JLabel boardImage;   //체스판 이미지 (한 장으로 크게)
	JPanel board;        //이미지 위에 겹쳐지는 16x16 투명 칸
	JPanel[][] chess=new JPanel[16][16];

	
	// 칸 하나에 JLabel 3장을 겹친다. 위에서부터 효과 -> 말 -> 바닥
	JLabel[][] effectLabel = new JLabel[16][16];  //효과 (얼음, 보호막 등 말 위에 덮는 표시)
	JLabel[][] pieceLabel = new JLabel[16][16];    //체스 말
	JLabel[][] floorLabel = new JLabel[16][16];    //바닥 (선택, 이동 가능, 카드 칸, 성벽)

	JLabel messageLabel;   //체스판 아래 안내 메시지
	Timer messageTimer;    //메시지 자동으로 숨기기

	// ===== 게임 상태 =====
	// 임시: GameManager 가 완성되면 턴, 시작 배치, 이동 처리는 그쪽으로 옮긴다
	static final int CARD_CELL_COUNT = 8;
	Board gameBoard = new Board();
	int turn = Piece.WHITE;
	Piece selected = null;                         //선택한 말 (없으면 null)
	boolean[][] movable = new boolean[16][16];     //선택한 말이 갈 수 있는 칸
	List<Piece> whiteCaptured = new ArrayList<>(); //백이 잡은 흑 말
	List<Piece> blackCaptured = new ArrayList<>(); //흑이 잡은 백 말
	Map<Integer, ImageIcon> effectIconCache = new HashMap<>();


	ImageIcon backgroundWhite;   //백 턴 배경
	ImageIcon backgroundBlack;   //흑 턴 배경
	ImageIcon nowBackground;     //현재 턴 배경


	JPanel PlayerWhite;    //백 플레이어 패널
	JPanel PlayerBlack;    //흑 플레이어 패널
	//카드보관함
	JLabel[] whiteCards = new JLabel[4];
	JLabel[] blackCards = new JLabel[4];
	//말 보관함
	JLabel[] whiteStorage = new JLabel[5];
	JLabel[] blackStorage = new JLabel[5];

	public MainPanel(GameFrame win) {

		this.win = win;
		setLayout(null);

		backgroundWhite = new ImageIcon("images/whiteback.png");
		backgroundBlack = new ImageIcon("images/blackback.png");
		nowBackground=backgroundWhite; // 현재 턴의 배경을 저장

		initMessage();
		initPlayerPanel();
		initBoard();
		newGame();

		setFocusable(true);
		addKeyListener(new KeyAdapter() {
			public void keyPressed(KeyEvent e) {
				if (e.getKeyChar() == ' ') {
					win.change("start");
				}
			}
			//if(체스판 들어오면 지우기)
		});
	}


	void initPlayerPanel() {
		 PlayerWhite = new JPanel();
		 PlayerBlack = new JPanel(); 
		  
		 PlayerWhite.setLayout(null); 
		 PlayerBlack.setLayout(null);
		  
		//player패널 상태 함수 (위치/크기/사진도 여기서 설정)
		PlayerPanelsetting(PlayerWhite, whiteCards, whiteStorage,
				WHITE_PANEL_IMG, WHITE_PANEL_Y, WHITE_CARD_RECT, WHITE_PIECE_RECT);
		PlayerPanelsetting(PlayerBlack, blackCards, blackStorage,
				BLACK_PANEL_IMG, BLACK_PANEL_Y, BLACK_CARD_RECT, BLACK_PIECE_RECT);

		add(PlayerWhite);
		add(PlayerBlack);
	}

	

	//player패널에 카드,보관 말 저장
	void PlayerPanelsetting(JPanel playerPanel, JLabel card[], JLabel pieceStorage[],
			String imagePath, int panelY, int[][] cardRect, int[][] pieceRect) {

		// 사진 원본 크기 -> 패널 너비(PANEL_W)에 맞춘 축소 비율
		ImageIcon raw = new ImageIcon(imagePath);
		double scale = (double) PANEL_W / raw.getIconWidth();
		int panelH = (int) Math.round(raw.getIconHeight() * scale);

		// 패널 위치/크기 (사진 비율 그대로)
		playerPanel.setBounds(PANEL_X, panelY, PANEL_W, panelH);
		playerPanel.setOpaque(false);

		// 카드 보관함 4칸 (사진의 카드 칸 위에 겹치게)
		for(int i=0; i<card.length; i++) {
			card[i] = new JLabel();
			int[] r = cardRect[i];
			card[i].setBounds((int)(r[0]*scale), (int)(r[1]*scale), (int)(r[2]*scale), (int)(r[3]*scale));
			playerPanel.add(card[i]);
		}

		// 말 보관함 5칸 (사진의 말 칸 위에 겹치게)
		for (int j = 0; j < pieceStorage.length; j++) {
			pieceStorage[j] = new JLabel();
			int[] r = pieceRect[j];
			pieceStorage[j].setBounds((int)(r[0]*scale), (int)(r[1]*scale), (int)(r[2]*scale), (int)(r[3]*scale));
			playerPanel.add(pieceStorage[j]);
		}

		// 플레이어 판 사진 (마지막에 add 해야 칸들 뒤쪽에 깔림)
		Image img = raw.getImage().getScaledInstance(PANEL_W, panelH, Image.SCALE_SMOOTH);
		JLabel panelImage = new JLabel(new ImageIcon(img));
		panelImage.setBounds(0, 0, PANEL_W, panelH);
		playerPanel.add(panelImage);
	}


	//체스판 모양
	void initBoard() {
		// 1) 16x16 투명 칸 (말/효과 표시용) - 이미지 테두리 안쪽에 맞춤
		board = new JPanel();
		board.setLayout(new GridLayout(16,16));
		board.setOpaque(false);
		board.setBounds(BOARD_X + BOARD_BORDER, BOARD_Y + BOARD_BORDER, CELL_SIZE * 16, CELL_SIZE * 16);

		for(int i=0; i<16; i++) {
			for(int j=0; j<16; j++) {
				chess[i][j]= new JPanel();
				chess[i][j].setLayout(null);
				chess[i][j].setOpaque(false);

				effectLabel[i][j] = new JLabel();
				pieceLabel[i][j] =  new JLabel();
				floorLabel[i][j] = new JLabel();

				effectLabel[i][j].setBounds(0,0,CELL_SIZE,CELL_SIZE);
				pieceLabel[i][j].setBounds(0,0,CELL_SIZE,CELL_SIZE);
				floorLabel[i][j].setBounds(0,0,CELL_SIZE,CELL_SIZE);

				// 먼저 add 한 것이 위에 그려진다: 효과 -> 말 -> 바닥
				chess[i][j].add(effectLabel[i][j]);
				chess[i][j].add(pieceLabel[i][j]);
				chess[i][j].add(floorLabel[i][j]);

				final int r = i, c = j;
				chess[i][j].addMouseListener(new MouseAdapter() {
					public void mousePressed(MouseEvent e) {
						onCellClick(r, c);
					}
				});

				board.add(chess[i][j]);
			}
		}

		// 2) 체스판 이미지 한 장 (크기에 맞게 축소)
		Image img = new ImageIcon("images/board.png").getImage()
				.getScaledInstance(BOARD_SIZE, BOARD_SIZE, Image.SCALE_SMOOTH);
		boardImage = new JLabel(new ImageIcon(img));
		boardImage.setBounds(BOARD_X, BOARD_Y, BOARD_SIZE, BOARD_SIZE);

		add(board);
		add(boardImage);
	}


	//체스판 아래 안내 메시지 칸
	void initMessage() {
		messageLabel = new JLabel("", SwingConstants.CENTER);
		messageLabel.setBounds(BOARD_X, BOARD_Y + BOARD_SIZE + 4, BOARD_SIZE, 30);
		messageLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
		messageLabel.setForeground(Color.WHITE);
		messageLabel.setBackground(new Color(0, 0, 0, 150));
		messageLabel.setOpaque(false);
		add(messageLabel);

		messageTimer = new Timer(2000, e -> {
			messageLabel.setText("");
			messageLabel.setOpaque(false);
			repaint();
		});
		messageTimer.setRepeats(false);
	}

	//안내 메시지를 2초 동안 보여준다
	void showMessage(String text) {
		messageLabel.setText(text);
		messageLabel.setOpaque(true);
		messageTimer.restart();
		repaint();
	}


	// ===================== 게임 진행 (임시) =====================

	//새 게임: 판 비우고 말 배치, 카드 칸 배치, 백부터 시작
	void newGame() {
		gameBoard.clear();
		whiteCaptured.clear();
		blackCaptured.clear();
		selected = null;
		movable = new boolean[16][16];
		turn = Piece.WHITE;
		nowBackground = backgroundWhite;

		setupPieces(Piece.BLACK, 0, 1);   //흑: 맨 위 2줄
		setupPieces(Piece.WHITE, 15, 14); //백: 맨 아래 2줄
		placeCardCells(new Random());

		refreshAll();
	}

	//가운데 8열(4~11열)에 일반 체스와 같은 배치
	void setupPieces(int team, int backRow, int pawnRow) {
		String[] order = {"rook", "knight", "bishop", "queen", "king", "bishop", "knight", "rook"};
		for (int k = 0; k < 8; k++) {
			int col = 4 + k;
			gameBoard.setPiece(createPiece(order[k], team, backRow, col), backRow, col);
			gameBoard.setPiece(createPiece("pawn", team, pawnRow, col), pawnRow, col);
		}
	}

	Piece createPiece(String name, int team, int r, int c) {
		Image img = Images.piece(name, team);
		switch (name) {
			case "king":   return new King(team, r, c, img);
			case "queen":  return new Queen(team, r, c, img);
			case "rook":   return new Rook(team, r, c, img);
			case "bishop": return new Bishop(team, r, c, img);
			case "knight": return new Knight(team, r, c, img);
			default:       return new Pawn(team, r, c, img);
		}
	}

	//숨은 발판: 시작 구역과 떨어진 3~12행의 빈 칸 중 랜덤
	void placeCardCells(Random rand) {
		int placed = 0;
		while (placed < CARD_CELL_COUNT) {
			int r = 3 + rand.nextInt(10);
			int c = rand.nextInt(16);
			if (gameBoard.isEmpty(r, c) && !gameBoard.isCardCell(r, c)) {
				gameBoard.setCardCell(r, c, true);
				placed++;
			}
		}
	}

	//칸 클릭: 내 말 선택 -> 이동 가능 칸 클릭으로 이동
	void onCellClick(int r, int c) {
		if (selected != null && movable[r][c]) {
			movePiece(selected, r, c);
			return;
		}

		Piece p = gameBoard.getPiece(r, c);
		if (p != null && p.getTeam() == turn) {
			if (p == selected) {          //같은 말 다시 누르면 선택 취소
				clearSelection();
			} else if (p.isIce()) {
				clearSelection();
				SoundManager.play(Sound.INVALID);
				showMessage("얼음 상태라 움직일 수 없습니다.");
			} else {
				selected = p;
				movable = p.getMoves(gameBoard);
				SoundManager.play(Sound.SELECT);
			}
		} else if (p != null && selected == null) {
			SoundManager.play(Sound.INVALID);
			showMessage((turn == Piece.WHITE ? "백" : "흑") + " 차례입니다.");
		} else {
			clearSelection();
		}
		refreshBoard();
	}

	void clearSelection() {
		selected = null;
		movable = new boolean[16][16];
		refreshBoard();
	}

	void movePiece(Piece p, int r, int c) {
		Piece captured = gameBoard.move(p, r, c);
		if (captured != null) {
			(turn == Piece.WHITE ? whiteCaptured : blackCaptured).add(captured);
			SoundManager.play(Sound.CAPTURE);
		} else {
			SoundManager.play(Sound.MOVE);
		}

		if (gameBoard.useCardCell(r, c)) {
			SoundManager.play(Sound.CARD_CELL);
			showMessage("카드 칸을 밟았습니다!");
			// TODO: 카드 뽑기 + CardPopup (GameManager.pickCard 완성 후)
		}

		selected = null;
		movable = new boolean[16][16];
		nextTurn();
	}

	//턴 넘김: 이번 턴 쪽 말의 효과 턴 감소, 성벽 턴 감소, 배경 바꾸기
	void nextTurn() {
		for (Piece p : gameBoard.getPieces(turn)) p.decreaseTurns();
		gameBoard.decreaseWallTurns();

		turn = (turn == Piece.WHITE) ? Piece.BLACK : Piece.WHITE;
		nowBackground = (turn == Piece.WHITE) ? backgroundWhite : backgroundBlack;
		refreshAll();
	}


	// ===================== 화면 갱신 =====================

	void refreshAll() {
		refreshBoard();
		refreshStorage(whiteStorage, whiteCaptured);
		refreshStorage(blackStorage, blackCaptured);
		repaint();
	}

	//판 위 256칸을 gameBoard 상태대로 다시 그린다
	void refreshBoard() {
		for (int r = 0; r < 16; r++) {
			for (int c = 0; c < 16; c++) {
				Piece p = gameBoard.getPiece(r, c);
				pieceLabel[r][c].setIcon(p == null ? null : Images.icon(p.getImage(), CELL_SIZE));
				effectLabel[r][c].setIcon(p == null ? null : effectIcon(p));
				floorLabel[r][c].setIcon(floorIcon(r, c));
			}
		}
		board.repaint();
	}

	//바닥 표시: 선택 > 이동 가능 > 성벽 > 카드 칸
	ImageIcon floorIcon(int r, int c) {
		String path = null;
		if (selected != null && selected.getRow() == r && selected.getCol() == c) path = "images/tile_selected.png";
		else if (movable[r][c]) path = "images/tile_movable.png";
		else if (gameBoard.isWall(r, c)) path = "images/wall.png";
		else if (gameBoard.isCardCell(r, c)) path = "images/tile_hidden.png";
		return path == null ? null : Images.icon(path, CELL_SIZE, CELL_SIZE);
	}

	//말 위에 덮는 상태 효과. 여러 개면 한 장에 겹쳐 그린다
	ImageIcon effectIcon(Piece p) {
		int flags = (p.isIce() ? 1 : 0) | (p.hasShield() ? 2 : 0) | (p.isReverse() ? 4 : 0)
				| (p.isPawnOnly() ? 8 : 0) | (p.isNoForward() ? 16 : 0);
		if (flags == 0) return null;
		return effectIconCache.computeIfAbsent(flags, f -> {
			BufferedImage img = new BufferedImage(CELL_SIZE, CELL_SIZE, BufferedImage.TYPE_INT_ARGB);
			Graphics2D g = img.createGraphics();
			g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
			int badge = CELL_SIZE / 2;
			if ((f & 1) != 0) g.drawImage(Images.get("images/ice.png"), 0, 0, CELL_SIZE, CELL_SIZE, null);
			if ((f & 2) != 0) g.drawImage(Images.get("images/shield.png"), 0, 0, CELL_SIZE, CELL_SIZE, null);
			if ((f & 4) != 0) g.drawImage(Images.get("images/marionette.png"), 0, 0, CELL_SIZE, CELL_SIZE, null);
			//작은 뱃지는 오른쪽 아래 / 왼쪽 아래
			if ((f & 8) != 0) g.drawImage(Images.get("images/detective.png"), CELL_SIZE - badge, CELL_SIZE - badge, badge, badge, null);
			if ((f & 16) != 0) g.drawImage(Images.get("images/strike.png"), 0, CELL_SIZE - badge, badge, badge, null);
			g.dispose();
			return new ImageIcon(img);
		});
	}

	//말 보관함: 잡은 말을 최근 것부터 최대 5개 표시
	void refreshStorage(JLabel[] slots, List<Piece> captured) {
		int start = Math.max(0, captured.size() - slots.length);
		for (int i = 0; i < slots.length; i++) {
			int idx = start + i;
			if (idx < captured.size()) {
				Rectangle b = slots[i].getBounds();
				int size = Math.min(b.width, b.height);
				slots[i].setHorizontalAlignment(SwingConstants.CENTER);
				slots[i].setIcon(Images.icon(captured.get(idx).getImage(), size));
			} else {
				slots[i].setIcon(null);
			}
		}
	}


	public void paintComponent(Graphics g) {
		super.paintComponent(g);
		g.drawImage(nowBackground.getImage(),0,0, getWidth(),getHeight(),this);
	}
}
