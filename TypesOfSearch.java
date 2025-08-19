import java.util.*;

class TypesOfSearch {
  int total_nodes;

  /***** MiniMax *****/
  public int minimax(int depth, GameBoard initialGameBoard) {
    long inicialTime = System.currentTimeMillis();
    total_nodes = 0;

    GameBoard board = max_minimax(depth - 1, initialGameBoard);

    long finalTime = System.currentTimeMillis() - inicialTime;

    System.out.println("Number of expanded nodes: " + total_nodes);
    System.out.println("Elapsed time: " + finalTime + "ms");
    System.out.println();

    return board.getPreviousMove();
  }

  // Returns the board (node) with the highest value
  public GameBoard max_minimax(int depth, GameBoard game_board) {
    if (game_board.checkGame() != 0 || depth == 0) {
      game_board.setGameScore(game_board.score(1));
      return game_board;
    }

    int maxValue = Integer.MIN_VALUE;

    LinkedList<GameBoard> childrenList = game_board.createChildren(1);
    GameBoard bestBoard = new GameBoard('_');
    GameBoard.copyBoard(bestBoard, game_board);

    for (GameBoard child_board : childrenList) {
      total_nodes += 1;
      GameBoard resultBoard = min_minimax(depth - 1, child_board);
      int score = resultBoard.getGameScore();

      System.out.println("Evaluating move: " + child_board.getPreviousMove() + " with score: " + score);

      if (score > maxValue) {
        maxValue = score;
        GameBoard.copyBoard(bestBoard, child_board);
        bestBoard.setGameScore(maxValue);
      }
    }

    return bestBoard;
  }

  // Returns the board (node) with the lowest value
  public GameBoard min_minimax(int depth, GameBoard game_board) {
    if (game_board.checkGame() != 0 || depth == 0) {
      game_board.setGameScore(game_board.score(2));
      return game_board;
    }

    int minValue = Integer.MAX_VALUE;

    LinkedList<GameBoard> childrenList = game_board.createChildren(2);
    GameBoard bestBoard = new GameBoard('_');
    GameBoard.copyBoard(bestBoard, game_board);

    for (GameBoard child_board : childrenList) {
      total_nodes += 1;
      GameBoard resultBoard = max_minimax(depth - 1, child_board);
      int score = resultBoard.getGameScore();

      System.out.println("Evaluating move: " + child_board.getPreviousMove() + " with score: " + score);

      if (score < minValue) {
        minValue = score;
        GameBoard.copyBoard(bestBoard, child_board);
        bestBoard.setGameScore(minValue);
      }
    }

    return bestBoard;
  }

  /***** Alpha-Beta *****/
  public int alpha_beta(int depth, GameBoard initialGameBoard) {
    long inicialTime = System.currentTimeMillis();
    int alpha = Integer.MIN_VALUE;
    int beta = Integer.MAX_VALUE;
    total_nodes = 0;

    GameBoard board = max_alpha_beta(depth - 1, alpha, beta, initialGameBoard);

    long finalTime = System.currentTimeMillis() - inicialTime;

    System.out.println("Number of expanded nodes: " + total_nodes);
    System.out.println("Elapsed time: " + finalTime + "ms");
    System.out.println();

    return board.getPreviousMove();
  }

  // Returns the board (node) with the highest value
  public GameBoard max_alpha_beta(int depth, int alpha, int beta, GameBoard game_board) {
    if (game_board.checkGame() != 0 || depth == 0) {
      game_board.setGameScore(game_board.score(1));
      return game_board;
    }

    int maxValue = Integer.MIN_VALUE;

    LinkedList<GameBoard> childrenList = game_board.createChildren(1);
    GameBoard bestBoard = new GameBoard('_');
    GameBoard.copyBoard(bestBoard, game_board);

    for (GameBoard child_board : childrenList) {
      total_nodes += 1;
      GameBoard resultBoard = min_alpha_beta(depth - 1, alpha, beta, child_board);
      int score = resultBoard.getGameScore();

      System.out.println("Evaluating move: " + child_board.getPreviousMove() + " with score: " + score);

      if (score > maxValue) {
        maxValue = score;
        GameBoard.copyBoard(bestBoard, child_board);
        bestBoard.setGameScore(maxValue);
      }
      if (maxValue >= beta) {
        bestBoard.setGameScore(maxValue);
        return bestBoard;
      }

      alpha = Math.max(alpha, maxValue);
    }

    return bestBoard;
  }

  // Returns the board (node) with the lowest value
  public GameBoard min_alpha_beta(int depth, int alpha, int beta, GameBoard game_board) {
    if (game_board.checkGame() != 0 || depth == 0) {
      game_board.setGameScore(game_board.score(2));
      return game_board;
    }

    int minValue = Integer.MAX_VALUE;

    LinkedList<GameBoard> childrenList = game_board.createChildren(2);
    GameBoard bestBoard = new GameBoard('_');
    GameBoard.copyBoard(bestBoard, game_board);

    for (GameBoard child_board : childrenList) {
      total_nodes += 1;
      GameBoard resultBoard = max_alpha_beta(depth - 1, alpha, beta, child_board);
      int score = resultBoard.getGameScore();

      System.out.println("Evaluating move: " + child_board.getPreviousMove() + " with score: " + score);

      if (score < minValue) {
        minValue = score;
        GameBoard.copyBoard(bestBoard, child_board);
        bestBoard.setGameScore(minValue);
      }
      if (minValue <= alpha) {
        bestBoard.setGameScore(minValue);
        return bestBoard;
      }

      beta = Math.min(beta, minValue);
    }

    return bestBoard;
  }

  /***** Monte Carlo Tree Search *****/
  public int monte_carlo_tree_search(int depth, GameBoard initialGameBoard, int currentPlayer) {
    long inicialTime = System.currentTimeMillis();
    total_nodes = 1;
    double upperConfidenceTrees = Double.MIN_VALUE;

    Node root = new Node(initialGameBoard);
    Node chosen = new Node(initialGameBoard);
    Node node;

    for (int i = 0; i < depth; i++) {
      node = root;

      LinkedList<Node> visited = new LinkedList<Node>();
      visited.add(node);

      while (!node.isLeaf()) {
        for (Node children : node.getChildrens()) {
          total_nodes += 1;

          if (upperConfidenceTrees < selectUCB(children.getGameBoard().getNumberVictory(), children.getGameBoard().getNumberSimulations(), i)) {
            chosen = children;
            upperConfidenceTrees = selectUCB(children.getGameBoard().getNumberVictory(), children.getGameBoard().getNumberSimulations(), i);
          }
        }

        upperConfidenceTrees = Double.MIN_VALUE;
        node = chosen;
        visited.add(node);
      }

      upperConfidenceTrees = Double.MIN_VALUE;

      node.addChildrens(GameBoard.possibleChildrens(node.getGameBoard(), currentPlayer));

      for (Node children : node.getChildrens()) {
        if (upperConfidenceTrees < selectUCB(children.getGameBoard().getNumberVictory(), children.getGameBoard().getNumberSimulations(), i)) {
          chosen = children;
          upperConfidenceTrees = selectUCB(children.getGameBoard().getNumberVictory(), children.getGameBoard().getNumberSimulations(), i);
        }
      }

      upperConfidenceTrees = Double.MIN_VALUE;
      int value = rollout(chosen.getGameBoard(), currentPlayer);

      GameBoard chosen_board = chosen.getGameBoard();
      chosen_board.setNumberVictory(value);
      chosen_board.setNumberSimulations();
      chosen.setGameBoard(chosen_board);

      for (Node fatherNode : visited) {
        chosen_board = fatherNode.getGameBoard();
        chosen_board.setNumberVictory(value);
        chosen_board.setNumberSimulations();
        fatherNode.setGameBoard(chosen_board);
      }
    }

    int choice = 0;

    Node new_node = new Node(initialGameBoard);

    for (Node auxNode : root.getChildrens()) {
      if (auxNode.getGameBoard().getNumberVictory() > choice) {
        choice = auxNode.getGameBoard().getNumberVictory();
        new_node = auxNode;
      }
    }

    long finalTime = System.currentTimeMillis() - inicialTime;

    System.out.println("Number of expanded nodes: " + total_nodes);
    System.out.println("Elapsed time: " + finalTime + "ms");
    System.out.println();

    return new_node.getGameBoard().getPreviousMove();
  }

  // Upper Confidence Trees value
  public double selectUCB(int numberVictory, int numberSimulations, int i) {
    if (numberSimulations == 0) {
      return Integer.MAX_VALUE;
    }

    return (double) ((numberVictory / numberSimulations) + (Math.sqrt(2) * Math.sqrt(Math.log(i) / numberSimulations)));
  }

  // Simulation with random moves
  public int rollout(GameBoard board, int currentPlayer) {
    GameBoard tempBoard = new GameBoard(board.getBoard());
    tempBoard.setPlayers(board.getPlayer(1), board.getPlayer(2));
    int player = currentPlayer;
    
    while (tempBoard.checkGame() == 0) {
      LinkedList<Integer> possibleActions = new LinkedList<Integer>();

      for (int i = 1; i < 8; i++) {
        if (tempBoard.validMove(i)) {
          possibleActions.add(i);
        }
      }

      if (!possibleActions.isEmpty()) {
        int randomIndex = (int) (Math.random() * possibleActions.size());
        int randomMove = possibleActions.get(randomIndex);
        tempBoard.makeMove(randomMove, player);
        
        // Switch player
        player = (player == 1) ? 2 : 1;
      } else {
        break; // No more moves possible
      }
    }

    int gameResult = tempBoard.checkGame();
    if (gameResult == 1) {
      return 1; // Player 1 wins
    } else if (gameResult == -1) {
      return 0; // Player 2 wins
    } else {
      return 0; // Draw
    }
  }
}