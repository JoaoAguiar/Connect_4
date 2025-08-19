import java.util.*;

class GameBoard {
  public char[][] board;
  public int previousMove;
  public int gameScore;
  public int numberSimulations;
  public int numberVictory;
  public Player player1;
  public Player player2;
  public LinkedList<GameBoard> children;
  public GameBoard board_father;

  /***** Board Creation *****/
  // Board with only the character 'character'
  public GameBoard(char character) {
    board = new char[6][7];
    gameScore = 0;

    for (int i = 0; i < 6; i++) {
      for (int j = 0; j < 7; j++) {
        board[i][j] = character;
      }
    }
  }

  // Board with the same characteristics as the matrix 'board'
  public GameBoard(char[][] board) {
    this.board = new char[6][7];

    for (int i = 0; i < 6; i++) {
      for (int j = 0; j < 7; j++) {
        this.board[i][j] = board[i][j];
      }
    }
  }

  /***** Setters *****/
  // Players in the game
  public void setPlayers(Player player1, Player player2) {
    this.player1 = new Player(player1.getSymbol(), player1.getName());
    this.player2 = new Player(player2.getSymbol(), player2.getName());
  }

  // Previous move
  public void setPreviousMove(int move) {
    previousMove = move;
  }

  // Board evaluation
  public void setGameScore(int gameScore) {
    this.gameScore = gameScore;
  }

  // Number of victories in simulations (Monte Carlo Tree Search)
  public void setNumberVictory(int value) {
    this.numberVictory += value;
  }

  // Number of simulations made (Monte Carlo Tree Search)
  public void setNumberSimulations() {
    this.numberSimulations++;
  }

  /***** Getters *****/
  // Game board
  public char[][] getBoard() {
    return board;
  }

  // Players in the game
  public Player getPlayer(int currentPlayer) {
    if (currentPlayer == 1) {
      return player1;
    }

    return player2;
  }

  // Previous move
  public int getPreviousMove() {
    return previousMove;
  }

  // Board evaluation
  public int getGameScore() {
    return gameScore;
  }

  // Number of victories in simulations (Monte Carlo Tree Search)
  public int getNumberVictory() {
    return numberVictory;
  }

  // Number of simulations made (Monte Carlo Tree Search)
  public int getNumberSimulations() {
    return numberSimulations;
  }

  /***** Auxiliary Functions *****/
  // Checks if the move is possible
  public boolean validMove(int move) {
    if (move > 7 || move < 1) {
      return false;
    }

    for (int i = 0; i < 6; i++) {
      if (board[i][move - 1] == '_') {
        return true;
      }
    }

    return false;
  }

  // Makes the move of a certain player
  public void makeMove(int move, int currentPlayer) {
    for (int i = 5; i >= 0; i--) {
      if (board[i][move - 1] == '_') {
        board[i][move - 1] = getPlayer(currentPlayer).getSymbol();
        setPreviousMove(move);
        break;
      }
    }

    numberSimulations = 0;
    numberVictory = 0;
  }

  // Calculates the board evaluation
  public int score(int currentPlayer) {
    int score = checkHorizontal() + checkVertical() + checkDiagonal1() + checkDiagonal2();

    // Add center column preference (slight bonus for center moves)
    for (int i = 0; i < 6; i++) {
      if (board[i][3] == getPlayer(currentPlayer).getSymbol()) {
        score += (currentPlayer == 1) ? 3 : -3;
      }
    }

    return score;
  }

  public int checkScore(String line) {
    char symbol1 = getPlayer(1).getSymbol();
    char symbol2 = getPlayer(2).getSymbol();
    int numberSymbol1 = 0;
    int numberSymbol2 = 0;

    for (int i = 0; i < line.length(); i++) {
      if (line.charAt(i) == symbol2) {
        numberSymbol2++;
      } else if (line.charAt(i) == symbol1) {
        numberSymbol1++;
      }
    }

    if (numberSymbol2 == 1 && numberSymbol1 == 0) {
      return -1;
    } else if (numberSymbol2 == 2 && numberSymbol1 == 0) {
      return -10;
    } else if (numberSymbol2 == 3 && numberSymbol1 == 0) {
      return -50;
    } else if (numberSymbol2 == 4 && numberSymbol1 == 0) {
      return -1000; // Winning condition for player 2
    } else if (numberSymbol2 == 0 && numberSymbol1 == 1) {
      return 1;
    } else if (numberSymbol2 == 0 && numberSymbol1 == 2) {
      return 10;
    } else if (numberSymbol2 == 0 && numberSymbol1 == 3) {
      return 50;
    } else if (numberSymbol2 == 0 && numberSymbol1 == 4) {
      return 1000; // Winning condition for player 1
    } else {
      return 0;
    }
  }

  // Creates children for a node in the tree
  public LinkedList<GameBoard> createChildren(int currentPlayer) {
    children = new LinkedList<GameBoard>();

    char[][] board = getBoard();
    GameBoard previous_board = new GameBoard(board);
    int move = 1;

    while (move < 8) {
      if (validMove(move)) {
        GameBoard new_board = new GameBoard(board);

        new_board.setPlayers(getPlayer(1), getPlayer(2));
        new_board.makeMove(move, currentPlayer);
        board_father = previous_board;

        children.add(new_board);
      }

      move++;
    }

    return children;
  }

  // Possible children of a board
  public static List<Node> possibleChildrens(GameBoard board, int currentPlayer) {
    LinkedList<Integer> possibleActions = new LinkedList<Integer>();
    LinkedList<Node> newChildrens = new LinkedList<Node>();

    for (int i = 1; i < 8; i++) {
      if (board.validMove(i)) {
        possibleActions.add(i);
      }
    }
    for (int action : possibleActions) {
      GameBoard newBoard = new GameBoard(board.getBoard());
      newBoard.setPlayers(board.getPlayer(1), board.getPlayer(2));
      newBoard.makeMove(action, currentPlayer);
      Node children = new Node(newBoard);
      newChildrens.add(children);
    }

    return newChildrens;
  }

  // Makes an exact copy of the board
  public static void copyBoard(GameBoard target, GameBoard board) {
    GameBoard new_board = new GameBoard(board.getBoard());
    target.board = new_board.board;

    target.setPlayers(board.getPlayer(1), board.getPlayer(2));
    target.setPreviousMove(board.getPreviousMove());
    target.setGameScore(board.getGameScore());
  }

  // Checks if there is any event in the game
  // Player1 win (1), player2 win (-1), draw (2) or nothing (0)
  public int checkGame() {
    if (checkDraw()) {
      return 2;
    } else if (checkHorizontal() >= 512 || checkVertical() >= 512 || checkDiagonal1() >= 512 || checkDiagonal2() >= 512) {
      return 1;
    } else if (checkHorizontal() <= -512 || checkVertical() <= -512 || checkDiagonal1() <= -512 || checkDiagonal2() <= -512) {
      return -1;
    } else {
      return 0;
    }
  }

  // Checks if there is a draw
  public Boolean checkDraw() {
    for (int i = 0; i < 7; i++) {
      if (board[0][i] == '_') {
        return false;
      }
    }

    return true;
  }

  // Checks the points in the rows
  public int checkHorizontal() {
    int lineScore = 0;
    String horizontalLine = "";

    for (int i = 0; i < 6; i++) {
      for (int j = 0; j < 4; j++) {
        horizontalLine += board[i][j];
        horizontalLine += board[i][j + 1];
        horizontalLine += board[i][j + 2];
        horizontalLine += board[i][j + 3];

        lineScore += checkScore(horizontalLine);

        horizontalLine = "";
      }
    }

    return lineScore;
  }

  // Checks the points in the columns
  public int checkVertical() {
    int lineScore = 0;
    String verticalLine = "";

    for (int i = 0; i < 7; i++) { // Iterate over columns
      for (int j = 0; j < 3; j++) { // Iterate over rows
        verticalLine += board[j][i];
        verticalLine += board[j + 1][i];
        verticalLine += board[j + 2][i];
        verticalLine += board[j + 3][i];

        lineScore += checkScore(verticalLine);

        verticalLine = "";
      }
    }

    return lineScore;
  }

  // Checks the points in the diagonals \
  public int checkDiagonal1() {
    int lineScore = 0;
    String diagonalLine = "";

    for (int i = 0; i < 3; i++) { // Iterate over rows
      for (int j = 0; j < 4; j++) { // Iterate over columns
        diagonalLine += board[i][j];
        diagonalLine += board[i + 1][j + 1];
        diagonalLine += board[i + 2][j + 2];
        diagonalLine += board[i + 3][j + 3];

        lineScore += checkScore(diagonalLine);

        diagonalLine = "";
      }
    }

    return lineScore;
  }

  // Checks the points in the diagonals /
  public int checkDiagonal2() {
    int lineScore = 0;
    String diagonalLine = "";

    for (int i = 0; i < 3; i++) { // Iterate over rows
      for (int j = 3; j < 7; j++) { // Iterate over columns
        diagonalLine += board[i][j];
        diagonalLine += board[i + 1][j - 1];
        diagonalLine += board[i + 2][j - 2];
        diagonalLine += board[i + 3][j - 3];

        lineScore += checkScore(diagonalLine);

        diagonalLine = "";
      }
    }

    return lineScore;
  }
}
