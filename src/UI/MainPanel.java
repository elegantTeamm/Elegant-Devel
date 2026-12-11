package UI;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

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

	
	JLabel[][] effectLabel = new JLabel[16][16];  //효과
	JLabel[][] pieceLabel = new JLabel[16][16];    //체스 말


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

		initPlayerPanel();
		initBoard();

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

				pieceLabel[i][j] =  new JLabel();
				effectLabel[i][j] = new JLabel();

				pieceLabel[i][j].setBounds(0,0,CELL_SIZE,CELL_SIZE);
				effectLabel[i][j].setBounds(0,0,CELL_SIZE,CELL_SIZE);

				chess[i][j].add(pieceLabel[i][j]);
				chess[i][j].add(effectLabel[i][j]);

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


	public void paintComponent(Graphics g) {
		super.paintComponent(g);
		g.drawImage(nowBackground.getImage(),0,0, getWidth(),getHeight(),this);
	}
}
