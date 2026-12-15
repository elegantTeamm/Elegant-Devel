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

import card.*;
import chessPiece.*;
import game.GameManager;
import game.Player;
import game.RecordFile;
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
	// 판 위의 말 배치와 같게: 흑은 위, 백은 아래
	static final int BLACK_PANEL_Y = 18;
	static final int WHITE_PANEL_Y = 313;

	// 플레이어 판 사진 (원본 크기: 백 1579x996, 흑 1448x1086)
	static final String WHITE_PANEL_IMG = "images/whitePlayerPanel.png";
	static final String BLACK_PANEL_IMG = "images/blackPlayerPanel.png";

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
	Thread messageThread; //메시지 자동으로 숨기기
	Thread winThread;     //체크메이트 연출 뒤 결과 창 표시

	// ===== 게임 상태 =====
	static final int CARD_CELL_COUNT = 8;
	GameManager gm = new GameManager();            //판, 턴, 플레이어(카드/잡은 말)
	Piece selected = null;                         //선택한 말 (없으면 null)
	boolean[][] movable = new boolean[16][16];     //선택한 말이 갈 수 있는 칸
	Card targetingCard = null;                     //대상 선택 중인 보관 카드 (없으면 null)
	boolean[][] targetable = new boolean[16][16];  //그 카드로 지정할 수 있는 칸
	boolean firstChosen = false;                   //두 번 클릭 카드: 첫 번째 대상을 골랐는지
	int firstR, firstC;                            //첫 번째로 고른 칸
	Player pickingPlayer = null;                   //마리오네트: 대상을 고르는 상대 (없으면 null)
	Random random = new Random();
	CardPopup popup = null;                        //떠 있는 카드 팝업 (없으면 null)
	boolean gameOver = false;
	WinFrame winFrame = null;                      //게임이 끝나면 뜨는 승리 창
	CheckmateBanner banner = null;                 //체크메이트 배너 (없으면 null)
	int passCount = 0;                             //둘 수가 없어 연속으로 넘긴 턴 수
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
				// 게임이 끝나 스페이스바가 켜졌을 때만: 판을 새로 만들고 시작 화면으로
				if (e.getKeyChar() == ' ' && win != null && win.isSpaceEnabled()) {
					newGame();
					win.change("start");
				}
			}
		});
	}


	void initPlayerPanel() {
		 PlayerWhite = new JPanel();
		 PlayerBlack = new JPanel(); 
		  
		 PlayerWhite.setLayout(null); 
		 PlayerBlack.setLayout(null);
		  
		// 두 사진은 같은 비율로 그려졌지만 원본 전체 크기가 달라서(백 1579, 흑 1448),
		// 각자 너비에 맞춰 줄이면 보관함 칸 크기가 달라진다.
		// -> 둘 다 백 사진 기준의 같은 배율로 줄여서 보관함 칸 크기를 맞춘다.
		double scale = (double) PANEL_W / new ImageIcon(WHITE_PANEL_IMG).getIconWidth();

		// 흑 판은 카드 칸 줄의 가운데가 백과 세로로 나란하도록 가로 위치를 옮긴다
		int blackX = PANEL_X + (int) Math.round((rowCenter(WHITE_CARD_RECT) - rowCenter(BLACK_CARD_RECT)) * scale);

		//player패널 상태 함수 (위치/크기/사진도 여기서 설정)
		PlayerPanelsetting(PlayerWhite, whiteCards, whiteStorage,
				WHITE_PANEL_IMG, PANEL_X, WHITE_PANEL_Y, scale, WHITE_CARD_RECT, WHITE_PIECE_RECT);
		PlayerPanelsetting(PlayerBlack, blackCards, blackStorage,
				BLACK_PANEL_IMG, blackX, BLACK_PANEL_Y, scale, BLACK_CARD_RECT, BLACK_PIECE_RECT);

		add(PlayerWhite);
		add(PlayerBlack);

		addHandListener(whiteCards, Piece.WHITE);
		addHandListener(blackCards, Piece.BLACK);
	}

	

	//원본 사진 기준 칸 줄의 가운데 x (첫 칸 왼쪽 ~ 마지막 칸 오른쪽)
	static double rowCenter(int[][] rect) {
		int[] last = rect[rect.length - 1];
		return (rect[0][0] + last[0] + last[2]) / 2.0;
	}

	//player패널에 카드,보관 말 저장
	void PlayerPanelsetting(JPanel playerPanel, JLabel card[], JLabel pieceStorage[],
			String imagePath, int panelX, int panelY, double scale, int[][] cardRect, int[][] pieceRect) {

		// 사진 원본 크기 x 배율 (두 판 모두 같은 배율)
		ImageIcon raw = new ImageIcon(imagePath);
		int panelW = (int) Math.round(raw.getIconWidth() * scale);
		int panelH = (int) Math.round(raw.getIconHeight() * scale);

		// 패널 위치/크기 (사진 비율 그대로)
		playerPanel.setBounds(panelX, panelY, panelW, panelH);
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
			//버림 대신 반올림: 사진의 칸과 1px 어긋나지 않게
			pieceStorage[j].setBounds((int)Math.round(r[0]*scale), (int)Math.round(r[1]*scale),
					(int)Math.round(r[2]*scale), (int)Math.round(r[3]*scale));
			playerPanel.add(pieceStorage[j]);
		}

		// 플레이어 판 사진 (마지막에 add 해야 칸들 뒤쪽에 깔림)
		Image img = raw.getImage().getScaledInstance(panelW, panelH, Image.SCALE_SMOOTH);
		JLabel panelImage = new JLabel(new ImageIcon(img));
		panelImage.setBounds(0, 0, panelW, panelH);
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
		messageLabel.setFont(Fonts.get(Font.BOLD, 16));
		messageLabel.setForeground(Color.WHITE);
		messageLabel.setBackground(new Color(0, 0, 0, 150));
		messageLabel.setOpaque(false);
		add(messageLabel);
	}

	//안내 메시지를 2초 동안 보여준다
	void showMessage(String text) {
		stopMessageThread();
		messageLabel.setText(text);
		messageLabel.setOpaque(true);
		messageThread = new Thread(new Runnable() {
			public void run() {
				final Thread worker = Thread.currentThread();
				try {
					Thread.sleep(2000);
				} catch (InterruptedException e) {
					worker.interrupt();
					return;
				}
				SwingUtilities.invokeLater(new Runnable() {
					public void run() {
						if (messageThread != worker) return; // 새 메시지를 이전 작업이 지우지 않게 한다
						messageThread = null;
						messageLabel.setText("");
						messageLabel.setOpaque(false);
						repaint();
					}
				});
			}
		}, "message-hide");
		messageThread.setDaemon(true);
		messageThread.start();
		repaint();
	}

	void stopMessageThread() {
		Thread worker = messageThread;
		messageThread = null;
		if (worker != null) worker.interrupt();
	}

	void stopWinThread() {
		Thread worker = winThread;
		winThread = null;
		if (worker != null) worker.interrupt();
	}


	// ===================== 게임 진행 =====================

	//새 게임: 판 비우고 말 배치, 카드 칸 배치, 백부터 시작
	void newGame() {
		stopMessageThread();
		stopWinThread();
		messageLabel.setText("");
		messageLabel.setOpaque(false);
		gm.reset();   //판, 턴, 카드, 잡은 말 초기화
		closePopupNow();
		if (winFrame != null) {
			winFrame.dispose();
			winFrame = null;
		}
		if (banner != null) {
			remove(banner);
			banner = null;
		}
		passCount = 0;
		gameOver = false;
		selected = null;
		movable = new boolean[16][16];
		cancelTargeting();
		nowBackground = backgroundWhite;

		setupPieces(Piece.BLACK, 0, 1);   //흑: 맨 위 2줄
		setupPieces(Piece.WHITE, 15, 14); //백: 맨 아래 2줄
		placeCardCells(random);

		refreshAll();
	}

	//가운데 8열(4~11열)에 일반 체스와 같은 배치
	void setupPieces(int team, int backRow, int pawnRow) {
		String[] order = {"rook", "knight", "bishop", "queen", "king", "bishop", "knight", "rook"};
		for (int k = 0; k < 8; k++) {
			int col = 4 + k;
			gm.getBoard().setPiece(createPiece(order[k], team, backRow, col), backRow, col);
			gm.getBoard().setPiece(createPiece("pawn", team, pawnRow, col), pawnRow, col);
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

	//숨은 발판: 4~11행의 빈 칸 중 랜덤. 양쪽 폰의 3칸 앞부터라 첫 수(폰 2칸)로는 밟을 수 없다
	void placeCardCells(Random rand) {
		int placed = 0;
		while (placed < CARD_CELL_COUNT) {
			int r = 4 + rand.nextInt(8);
			int c = rand.nextInt(16);
			if (gm.getBoard().isEmpty(r, c) && !gm.getBoard().isCardCell(r, c)) {
				gm.getBoard().setCardCell(r, c, true);
				placed++;
			}
		}
	}

	//칸 클릭: 내 말 선택 -> 이동 가능 칸 클릭으로 이동
	void onCellClick(int r, int c) {
		if (gameOver || popup != null) return;

		//카드 대상 선택 중이면 말 선택/이동 대신 대상 지정
		//즉시 카드 대상 선택: 고를 때까지 강제 (손패 카드가 아니라 removeCard 안 함)
		if (pickingPlayer != null) {
			Card card = targetingCard;
			String wrongMsg = card.isOpponentPick() ? "폰을 선택해야 합니다." : "대상을 선택해야 합니다.";

			//두 번 클릭 카드
			if (card.isTwoStep()) {
				if (!firstChosen) {
					if (targetable[r][c]) {
						firstR = r;
						firstC = c;
						firstChosen = true;
						targetable = new boolean[16][16];
						for (int i = 0; i < 16; i++) {
							for (int j = 0; j < 16; j++) {
								if (card.canTarget2(gm, pickingPlayer, firstR, firstC, i, j)) {
									targetable[i][j] = true;
								}
							}
						}
						refreshBoard();
						showMessage("두 번째 대상을 선택하세요.");
					} else {
						showMessage(wrongMsg);
					}
				} else if (r == firstR && c == firstC) {
					//첫 번째 칸을 다시 누르면 처음 단계로
					firstChosen = false;
					fillTargets(card, pickingPlayer);
					refreshBoard();
				} else if (targetable[r][c]) {
					card.useOn2(gm, pickingPlayer, firstR, firstC, r, c);
					promotePawns();   //카드로 끝줄에 닿은 폰도 승급
					pickingPlayer = null;
					cancelTargeting();
					refreshAll();
					showMessage("「" + card.getName() + "」 발동!");
					nextTurn();
				} else {
					showMessage(wrongMsg);
				}
				return;
			}

			//대상 하나 카드
			if (targetable[r][c]) {
				card.useOn(gm, pickingPlayer, r, c);
				promotePawns();   //카드로 끝줄에 닿은 폰도 승급
				pickingPlayer = null;
				cancelTargeting();
				refreshAll();
				showMessage("「" + card.getName() + "」 발동!");
				nextTurn();
			} else {
				showMessage(wrongMsg);
			}
			return;
		}

		if (targetingCard != null) {
			//두 번 클릭 카드
			if (targetingCard.isTwoStep()) {
				Player player = gm.getCurrentPlayer();
				Card card = targetingCard;
				if (!targetable[r][c]) {
					cancelTargeting();
					refreshBoard();
					showMessage("카드 사용을 취소했습니다.");
				} else if (!firstChosen) {
					//첫 번째 대상 저장 후 두 번째 대상 칸 찾기
					firstR = r;
					firstC = c;
					firstChosen = true;
					targetable = new boolean[16][16];
					for (int i = 0; i < 16; i++) {
						for (int j = 0; j < 16; j++) {
							if (card.canTarget2(gm, player, firstR, firstC, i, j)) {
								targetable[i][j] = true;
							}
						}
					}
					refreshBoard();
					showMessage("두 번째 대상을 선택하세요. (카드를 다시 누르면 취소)");
				} else {
					card.useOn2(gm, player, firstR, firstC, r, c);
					promotePawns();   //카드로 끝줄에 닿은 폰도 승급
					player.removeCard(card);
					cancelTargeting();
					refreshAll();
					showMessage("「" + card.getName() + "」 발동!");
				}
				return;
			}

			if (targetable[r][c]) {
				Player player = gm.getCurrentPlayer();
				Card card = targetingCard;
				card.useOn(gm, player, r, c);
				promotePawns();   //카드로 끝줄에 닿은 폰도 승급
				player.removeCard(card);
				cancelTargeting();
				refreshAll();
				showMessage("「" + card.getName() + "」 발동!");
			} else {
				cancelTargeting();
				refreshBoard();
				showMessage("카드 사용을 취소했습니다.");
			}
			return;
		}

		if (selected != null && movable[r][c]) {
			movePiece(selected, r, c);
			return;
		}

		Piece p = gm.getBoard().getPiece(r, c);
		if (p != null && p.getTeam() == gm.getTurn()) {
			if (p == selected) {          //같은 말 다시 누르면 선택 취소
				clearSelection();
			} else if (gm.isKingOnly() && !(p instanceof King)) {   //무인도 표류: 킹만 이동
				clearSelection();
				SoundManager.play(Sound.INVALID);
				showMessage("이번 턴은 킹만 움직일 수 있습니다.");
			} else if (p.isIce()) {
				clearSelection();
				SoundManager.play(Sound.INVALID);
				showMessage("얼음 상태라 움직일 수 없습니다.");
			} else {
				selected = p;
				movable = gm.getLegalMoves(p);   //자기 킹이 체크가 되는 칸은 빠짐
				SoundManager.play(Sound.SELECT);
			}
		} else if (p != null && selected == null) {
			SoundManager.play(Sound.INVALID);
			showMessage((gm.getTurn() == Piece.WHITE ? "백" : "흑") + " 차례입니다.");
		} else {
			clearSelection();
		}
		refreshBoard();
	}

	//chooser가 고를 수 있는 칸을 targetable에 채운다. 하나라도 있으면 true
	boolean fillTargets(Card card, Player chooser) {
		targetable = new boolean[16][16];
		boolean found = false;
		for (int r = 0; r < 16; r++) {
			for (int c = 0; c < 16; c++) {
				if (card.canTarget(gm, chooser, r, c)) {
					targetable[r][c] = true;
					found = true;
				}
			}
		}
		return found;
	}

	//대상 선택 모드 해제
	void cancelTargeting() {
		targetingCard = null;
		targetable = new boolean[16][16];
		firstChosen = false;
		pickingPlayer = null;
	}

	void clearSelection() {
		selected = null;
		movable = new boolean[16][16];
		refreshBoard();
	}

	
	void movePiece(Piece p, int r, int c) {
		// 천사의 가호: 잡으려는 말에 방어막이 있으면 방어막만 없애고 공격은 막힘
		// (옮기기 전에 확인해야 한다. 옮긴 뒤에는 그 칸에 내 말이 있다)
		Piece target = gm.getBoard().getPiece(r, c);
		if (target != null && target.isEnemy(p) && target.hasShield()) {
			target.setShield(false);
			SoundManager.play(Sound.INVALID);
			selected = null;
			movable = new boolean[16][16];
			showMessage("방어막이 공격을 막았습니다!");
			nextTurn();   // 공격한 말은 제자리, 턴은 소모
			return;
		}

		Piece captured = gm.getBoard().move(p, r, c);
		if (captured != null) {
			if (!(captured instanceof King)) {   //킹을 잡으면 바로 게임이 끝나므로 보관함에 넣지 않는다
				gm.getPlayer(gm.getTurn()).addCaptured(captured);
			}
			SoundManager.play(Sound.ofCaptured(captured));   //잡힌 말마다 다른 소리
		} else {
			SoundManager.play(Sound.MOVE);
		}

		selected = null;
		movable = new boolean[16][16];

		// 폰 승급: 상대 쪽 끝줄에 닿은 폰은 룩으로
		if (!(captured instanceof King)) {
			promotePawns();
		}

		// 예외 대비: 킹이 잡히면 배너 없이 바로 승리 (정상이면 체크메이트로 먼저 끝난다)
		if (captured instanceof King) {
			refreshAll();
			gameOver = true;
			SoundManager.play(Sound.CHECKMATE);
			showWin(gm.getTurn());
			if (win != null) win.gameEnd();
			return;
		}

		if (gm.getBoard().useCardCell(r, c)) {
			refreshAll();
			SoundManager.play(Sound.CARD_CELL);
			drawCard();
		} else {
			nextTurn();
		}
	}


	// 폰 승급: 판 전체에서 상대 쪽 끝줄(백 0행, 흑 15행)에 있는 폰을 효과 없는 새 룩으로 바꾼다
	// (지금 소속 팀 기준. 마리오네트로 넘어간 폰도 새 팀 기준. 몰락한 여왕으로 만든 폰은 제외)
	void promotePawns() {
		for (int c = 0; c < 16; c++) {
			Piece top = gm.getBoard().getPiece(0, c);
			if (top instanceof Pawn && top.getTeam() == Piece.WHITE && !((Pawn) top).isNoPromotion()) {
				gm.getBoard().setPiece(createPiece("rook", Piece.WHITE, 0, c), 0, c);
			}
			Piece bottom = gm.getBoard().getPiece(15, c);
			if (bottom instanceof Pawn && bottom.getTeam() == Piece.BLACK && !((Pawn) bottom).isNoPromotion()) {
				gm.getBoard().setPiece(createPiece("rook", Piece.BLACK, 15, c), 15, c);
			}
		}
	}

	// 이긴 팀 색의 승리 창(새 JFrame)을 게임 화면 가운데에 띄운다. 창을 X로 닫으면 시작 화면으로 간다
	void showWin(int winner) {
		winFrame = new WinFrame(winner);
		winFrame.addWindowListener(new WindowAdapter() {
			public void windowClosing(WindowEvent e) {
				returnToStart();
			}
		});
		winFrame.open(this);
	}

	// 게임 종료 처리: 판을 새로 만들고, 스페이스바를 다시 켜고, 시작 화면으로
	void returnToStart() {
		newGame();
		if (win != null) {
			win.gameEnd();
			win.change("start");
		}
	}


	// ===================== 카드 =====================

	// 카드 칸 도착: 카드를 뽑아 팝업으로 보여주고, 닫으면 보관함에 넣거나(보관) 발동한 뒤(즉시) 턴을 넘긴다
	void drawCard() {
		final Card card = gm.pickCard();
		final Player player = gm.getCurrentPlayer();
		String who = (gm.getTurn() == Piece.WHITE) ? "백" : "흑";

		String caption;
		if (card.isNow()) {
			caption = who + ": 즉시 발동 카드!";
		} else if (!player.isHandFull()) {
			caption = who + ": 보관함에 넣었습니다";
		} else {
			caption = who + ": 보관함이 가득 차서 버려집니다";
		}

		showPopup(new CardPopup(card, caption, true, new Runnable() {
			public void run() {
				if (card.isNow() && (card.isOpponentPick() || card.getTargetType() != Card.TARGET_NONE)) {
					//대상이 필요한 즉시 카드: 대상을 고른 뒤에 턴을 넘김 (마리오네트는 상대가 고름)
					popup = null;
					Player chooser;
					if (card.isOpponentPick()) {
						chooser = gm.getOpponent(player);
					} else {
						chooser = player;
					}
					if (!fillTargets(card, chooser)) {
						cancelTargeting();
						showMessage("지정할 수 있는 대상이 없습니다.");
						nextTurn();
						return;
					}
					targetingCard = card;
					pickingPlayer = chooser;
					refreshBoard();
					if (card.isOpponentPick()) {
						showMessage((chooser.getTeam() == Piece.WHITE ? "백" : "흑") + ": 마리오네트! 빼앗을 상대 폰을 하나 고르세요.");
					} else {
						showMessage("「" + card.getName() + "」: 대상을 선택하세요.");
					}
					return;
				}
				if (card.isNow()) {
					card.use(gm, player);   //즉시 발동
					promotePawns();   //카드로 끝줄에 닿은 폰도 승급
					refreshAll();
					showMessage("「" + card.getName() + "」 발동!");
				} else {
					player.addCard(card);   //가득 차 있으면 안 들어감 (버려짐)
				}
				nextTurn();
			}
		}));
	}

	//카드 창(새 JFrame)을 게임 화면 가운데에 띄운다. 창이 떠 있는 동안 판 클릭은 무시
	void showPopup(CardPopup p) {
		closePopupNow();
		popup = p;
		p.open(this);
	}

	//떠 있는 카드 창을 결과 처리 없이 닫는다 (새 게임 등)
	void closePopupNow() {
		if (popup != null) {
			popup.closeSilently();
			popup = null;
		}
	}

	// 보관 카드 슬롯 클릭: 자기 차례에 자기 카드를 누르면 카드 앞면을 크게 보여준다
	void addHandListener(JLabel[] slots, int team) {
		for (int i = 0; i < slots.length; i++) {
			final int idx = i;
			slots[i].addMouseListener(new MouseAdapter() {
				public void mousePressed(MouseEvent e) {
					onHandClick(team, idx);
				}
			});
		}
	}

	void onHandClick(int team, int idx) {
		if (gameOver || popup != null) return;
		if (pickingPlayer != null) return;   //마리오네트 선택 중에는 카드 못 씀
		List<Card> hand = gm.getPlayer(team).getHand();
		if (idx >= hand.size()) return;
		if (team != gm.getTurn()) {
			SoundManager.play(Sound.INVALID);
			showMessage("자기 차례에만 카드를 볼 수 있습니다.");
			return;
		}
		SoundManager.play(Sound.CLICK);
		Card card = hand.get(idx);
		Player player = gm.getPlayer(team);

		//선택 중인 카드를 다시 누르면 취소
		if (card == targetingCard) {
			cancelTargeting();
			refreshBoard();
			showMessage("카드 사용을 취소했습니다.");
			return;
		}

		//대상이 필요 없는 카드: 바로 발동 (보관 카드는 턴을 쓰지 않음)
		if (card.getTargetType() == Card.TARGET_NONE) {
			cancelTargeting();
			card.use(gm, player);
			promotePawns();   //카드로 끝줄에 닿은 폰도 승급
			player.removeCard(card);
			refreshAll();
			showMessage("「" + card.getName() + "」 발동!");
			return;
		}
		
		cancelTargeting();
		//대상이 필요한 카드: 지정할 수 있는 칸을 찾아서 선택 모드로
		clearSelection();
		boolean[][] can = new boolean[16][16];
		boolean found = false;
		for (int r = 0; r < 16; r++) {
			for (int c = 0; c < 16; c++) {
				if (card.canTarget(gm, player, r, c)) {
					can[r][c] = true;
					found = true;
				}
			}
		}
		if (!found) {
			cancelTargeting();
			refreshBoard();
			showMessage("지정할 수 있는 대상이 없습니다.");
			return;
		}
		targetingCard = card;
		targetable = can;
		refreshBoard();
		showMessage("대상을 선택하세요. (카드를 다시 누르면 취소)");
	}

	//턴 넘김: 턴 처리는 GameManager, 여기선 배경 바꾸기와 화면 갱신만
	void nextTurn() {
		int before = gm.getTurn();
		gm.nextTurn();
		cancelTargeting();
		nowBackground = (gm.getTurn() == Piece.WHITE) ? backgroundWhite : backgroundBlack;
		popup = null;
		refreshAll();
		if (gm.getTurn() == before) {   //차례가 다시 돌아왔으면 상대 턴을 건너뛴 것
			if (gm.isNoCheckmate()) {   //화장실 카드로 얻은 추가 턴
				showMessage("상대의 턴을 건너뛰었습니다! 추가 턴에는 체크메이트할 수 없습니다.");
			} else {
				showMessage("상대의 턴이 건너뛰어졌습니다!");
			}
		}

		// 새 턴의 팀 검사: 체크메이트 -> 무승부 -> 둘 수 없음 -> 체크
		int team = gm.getTurn();
		int enemy = (team == Piece.WHITE) ? Piece.BLACK : Piece.WHITE;
		if (gm.isCheckmate(team)) {
			endGame(enemy);
			return;
		}
		if (gm.isDraw(team)) {
			endGame(WinFrame.DRAW);
			return;
		}
		if (!gm.hasLegalMove(team)) {
			// 추가 턴이라 체크메이트가 안 되는 경우: 턴을 넘긴다
			if (passCount < 2) {   //양쪽 다 못 두면 무한히 넘기지 않게
				passCount++;
				nextTurn();
				if (!gameOver) {
					showMessage("둘 수 있는 수가 없어 턴이 넘어갑니다.");
				}
			}
			return;
		}
		passCount = 0;
		if (gm.isCheck(team)) {
			SoundManager.play(Sound.CHECK);
			showMessage("체크!");
		}
	}

	// 체크메이트: 배너를 3.5초 보여준 뒤 승리 창을 띄운다. 무승부는 바로 무승부 창. 스페이스바를 켠다
	void endGame(final int winner) {
		stopWinThread();
		gameOver = true;   //배너가 떠 있는 동안 클릭 무시
		selected = null;
		movable = new boolean[16][16];
		refreshAll();

		// 승패 기록을 파일(record.txt)에 저장
		RecordFile.save(winner == WinFrame.DRAW ? "무승부" : winner == Piece.WHITE ? "백팀 승리" : "흑팀 승리");

		// 무승부: 배너 없이 바로 무승부 창
		if (winner == WinFrame.DRAW) {
			showWin(winner);
			if (win != null) win.gameEnd();
			return;
		}

		SoundManager.play(Sound.CHECKMATE);
		banner = new CheckmateBanner();
		banner.setBounds(0, 0, getWidth() > 0 ? getWidth() : 1080, getHeight() > 0 ? getHeight() : 692);
		add(banner, 0);   //맨 위에
		revalidate();
		repaint();

		winThread = new Thread(new Runnable() {
			public void run() {
				final Thread worker = Thread.currentThread();
				try {
					Thread.sleep(3500);
				} catch (InterruptedException e) {
					worker.interrupt();
					return;
				}
				SwingUtilities.invokeLater(new Runnable() {
					public void run() {
						if (winThread != worker || !gameOver) return; // 새 게임 뒤 이전 결과 창 방지
						winThread = null;
						showWin(winner);
						if (win != null) win.gameEnd();
					}
				});
			}
		}, "win-delay");
		winThread.setDaemon(true);
		winThread.start();
	}


	// ===================== 화면 갱신 =====================

	void refreshAll() {
		refreshBoard();
		refreshStorage(whiteStorage, Piece.WHITE, gm.getPlayer(Piece.WHITE).getCaptured());
		refreshStorage(blackStorage, Piece.BLACK, gm.getPlayer(Piece.BLACK).getCaptured());
		refreshHand(whiteCards, gm.getPlayer(Piece.WHITE).getHand());
		refreshHand(blackCards, gm.getPlayer(Piece.BLACK).getHand());
		repaint();
	}

	//판 위 256칸을 gm.getBoard() 상태대로 다시 그린다
	void refreshBoard() {
		for (int r = 0; r < 16; r++) {
			for (int c = 0; c < 16; c++) {
				Piece p = gm.getBoard().getPiece(r, c);
				pieceLabel[r][c].setIcon(p == null ? null : Images.icon(p.getImage(), CELL_SIZE));
				effectLabel[r][c].setIcon(p == null ? null : effectIcon(p));
				floorLabel[r][c].setIcon(floorIcon(r, c));
			}
		}
		board.repaint();
	}

	//바닥 표시: 선택 > 이동 가능 > 대상 > 성벽 > 카드 칸
	ImageIcon floorIcon(int r, int c) {
		String path = null;
		if (selected != null && selected.getRow() == r && selected.getCol() == c) path = "images/tile_selected.png";
		else if (firstChosen && r == firstR && c == firstC) path = "images/tile_selected.png";   //두 번 클릭 카드의 첫 대상
		else if (movable[r][c]) path = "images/tile_movable.png";
		else if (targetable[r][c]) path = "images/tile_movable.png";   //카드 대상
		else if (gm.getBoard().isWall(r, c)) path = "images/wall.png";
		else if (gm.getBoard().isCardCell(r, c)) path = "images/tile_card_large.png";
		return path == null ? null : Images.icon(path, CELL_SIZE, CELL_SIZE);
	}

	//말 위에 덮는 상태 효과. 여러 개면 한 장에 겹쳐 그린다
	ImageIcon effectIcon(Piece p) {
		int flags = (p.isIce() ? 1 : 0) | (p.hasShield() ? 2 : 0) | (p.isPuppet() ? 4 : 0)
				| (p.isPawnOnly() ? 8 : 0) | (p.isNoForward() ? 16 : 0)
				| (p instanceof King && gm.isCheck(p.getTeam()) ? 32 : 0);   //체크당한 킹
		if (flags == 0) return null;
		ImageIcon icon = effectIconCache.get(flags);
		if (icon == null) {   //처음 나온 조합이면 만들어서 저장
			BufferedImage img = new BufferedImage(CELL_SIZE, CELL_SIZE, BufferedImage.TYPE_INT_ARGB);
			Graphics2D g = img.createGraphics();
			g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
			int badge = CELL_SIZE / 2;
			if ((flags & 1) != 0) g.drawImage(Images.get("images/ice.png"), 0, 0, CELL_SIZE, CELL_SIZE, null);
			if ((flags & 2) != 0) g.drawImage(Images.get("images/shield.png"), 0, 0, CELL_SIZE, CELL_SIZE, null);
			if ((flags & 4) != 0) g.drawImage(Images.get("images/marionette.png"), 0, 0, CELL_SIZE, CELL_SIZE, null);
			//작은 뱃지는 오른쪽 아래 / 왼쪽 아래
			if ((flags & 8) != 0) g.drawImage(Images.get("images/detective.png"), CELL_SIZE - badge, CELL_SIZE - badge, badge, badge, null);
			if ((flags & 16) != 0) g.drawImage(Images.get("images/strike.png"), 0, CELL_SIZE - badge, badge, badge, null);
			if ((flags & 32) != 0) g.drawImage(Images.get("images/tile_check.png"), 0, 0, CELL_SIZE, CELL_SIZE, null);
			g.dispose();
			icon = new ImageIcon(img);
			effectIconCache.put(flags, icon);
		}
		return icon;
	}

	//카드 보관함: 등급 색 뒷면 + 마우스를 올리면 카드 이름과 설명
	void refreshHand(JLabel[] slots, List<Card> hand) {
		for (int i = 0; i < slots.length; i++) {
			if (i < hand.size()) {
				Card c = hand.get(i);
				Rectangle b = slots[i].getBounds();
				int h = b.height - 4, w = h * 3 / 4;
				if (w > b.width - 4) { w = b.width - 4; h = w * 4 / 3; }
				slots[i].setHorizontalAlignment(SwingConstants.CENTER);
				String front = CardInfo.frontImage(c);   //앞면 그림이 있으면 앞면, 없으면 등급 뒷면
				slots[i].setIcon(Images.icon(front != null ? front : CardInfo.backImage(c.getGrade()), w, h));
				slots[i].setToolTipText(c.getName() + " (" + CardInfo.gradeName(c.getGrade()) + "): " + CardInfo.description(c));
			} else {
				slots[i].setIcon(null);
				slots[i].setToolTipText(null);
			}
		}
	}

	//말 보관함: 같은 종류는 한 칸에 모으고 오른쪽 아래에 개수(x1, x2 ...)를 표시한다. 먼저 잡은 종류부터
	//보관함 전용 그림(예: black_slot_white_pawn.png)이 있으면 그걸로, 없으면 판 위 말 그림으로
	void refreshStorage(JLabel[] slots, int ownerTeam, List<Piece> captured) {
		List<Piece> kinds = new ArrayList<>();      //종류별 대표 말
		List<Integer> counts = new ArrayList<>();   //종류별 개수
		for (Piece p : captured) {
			int found = -1;
			for (int k = 0; k < kinds.size(); k++) {
				Piece kind = kinds.get(k);
				if (kind.getClass() == p.getClass() && kind.getTeam() == p.getTeam()) found = k;
			}
			if (found < 0) {
				kinds.add(p);
				counts.add(1);
			} else {
				counts.set(found, counts.get(found) + 1);
			}
		}

		for (int i = 0; i < slots.length; i++) {
			if (i < kinds.size()) {
				Piece p = kinds.get(i);
				Rectangle b = slots[i].getBounds();
				ImageIcon slotIcon = Images.capturedSlotIcon(ownerTeam, p, b.width - 4, b.height - 4);   //칸 테두리는 보이게
				if (slotIcon == null) slotIcon = Images.icon(p.getImage(), Math.min(b.width, b.height));
				slots[i].setIcon(new CountIcon(slotIcon, counts.get(i), b.width, b.height));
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
