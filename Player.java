import java.util.*;

class Player {
  public char symbol;
  public String name;

  /***** Player Creation *****/
  public Player(char symbol, String name) {
    this.symbol = symbol;
    this.name = name;
  }

  public Player(Player player) {
    this.symbol = player.getSymbol();
    this.name = player.getName();
  }

  /***** Getters *****/
  public char getSymbol() {
    return symbol;
  }

  public String getName() {
    return name;
  }
}
