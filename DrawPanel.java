import java.awt.event.MouseListener;
import java.awt.event.MouseEvent;
import javax.imageio.ImageIO;
import javax.swing.JPanel;
import java.awt.Graphics;
import java.awt.*;
import java.io.File;
import java.io.IOException;

class DrawPanel extends JPanel implements MouseListener {

    private Deck deck;
    private Card[][] cardGrid = new Card[3][3];

    public DrawPanel() {
        deck = new Deck();
        deck.shuffleDeck();
        for (int x = 0; x < 3; x++) {
            for (int y = 0; y < 3; y++) {
                cardGrid[x][y] = deck.drawCard();
            }
        }
        this.addMouseListener(this);
    }

    boolean[][] selectedCards = new boolean[3][3];
    Rectangle button = new Rectangle(130, 450, 100, 40);

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        for (int x = 50; x < 300; x += 100) {
            for (int y = 10; y < 320; y += 150) {
                g.drawImage(cardGrid[(x - 50) / 100][(y - 10) / 150].getImage(), x, y, null);
                cardGrid[(x - 50) / 100][(y - 10) / 150].setHitbox(new Rectangle(x, y, cardGrid[(x - 50) / 100][(y - 10) / 150].getImage().getWidth(), cardGrid[(x - 50) / 100][(y - 10) / 150].getImage().getHeight()));
                if (selectedCards[(x - 50) / 100][(y - 10) / 150] && !cardGrid[(x - 50) / 100][(y - 10) / 150].getFileName().equals("card_back.png")) {
                    g.drawRect(x, y, cardGrid[(x - 50) / 100][(y - 10) / 150].getImage().getWidth(), cardGrid[(x - 50) / 100][(y - 10) / 150].getImage().getHeight());
                }
            }
        }
        g.drawRect(button.x, button.y, button.width, button.height);
        g.drawString("Reset", 165, 475);
        g.drawString("There are " + deck.getDeck().size() + " cards in the deck",350, 250);
        if (!deck.getDeck().isEmpty()) {
            try {
                g.drawImage(ImageIO.read(new File("images/card_back.png")), 400, 160, null);
            } catch (IOException e) {
                System.out.println("IOException e");
            }
        }
        if (!isMovePossible()) {
            g.drawString("There are no more possible moves",85, 400);
        }
    }

    public int returnTotal(Card[][] array, boolean[][] boolArray) {
        int totalValue = 0;
        for (int i = 0; i < array.length; i++) {
            for (int j = 0; j < array[i].length; j++) {
                if (boolArray[i][j]) {
                    if ((cardGrid[i][j].getValue().equals("J") || cardGrid[i][j].getValue().equals("Q") || cardGrid[i][j].getValue().equals("K") || cardGrid[i][j].getValue().equals("x"))) {
                        return 0;
                    } else if (cardGrid[i][j].getValue().equals("A")) {
                       totalValue++;
                   } else {
                       totalValue += Integer.parseInt(cardGrid[i][j].getValue());
                   }
                }
            }
        }
        return totalValue;
    }

    public int returnTotal(Card one, Card two) {
        int totalValue = 0;
        if ((one.getValue().equals("J") || one.getValue().equals("Q") || one.getValue().equals("K") || one.getValue().equals("x"))) {
            return 0;
        } else if (one.getValue().equals("A")) {
            totalValue++;
        } else {
            totalValue += Integer.parseInt(one.getValue());
        }
        if ((two.getValue().equals("J") || two.getValue().equals("Q") || two.getValue().equals("K") || two.getValue().equals("x"))) {
            return 0;
        } else if (two.getValue().equals("A")) {
            totalValue++;
        } else {
            totalValue += Integer.parseInt(two.getValue());
        }
        return totalValue;
    }

    public int countTrueValues(boolean[][] array) {
        int count = 0;
        for (int i = 0; i < array.length; i++) {
            for (int j = 0; j < array[i].length; j++) {
                if (array[i][j]) {
                    count++;
                }
            }
        }
        return count;
    }

    public void replaceCards(Card[][] array, boolean[][] boolArray) {
        for (int i = 0; i < array.length; i++) {
            for (int j = 0; j < array[i].length; j++) {
                if (boolArray[i][j] && !deck.getDeck().isEmpty()) {
                    cardGrid[i][j] = deck.drawCard();
                } else if (boolArray[i][j]) {
                    cardGrid[i][j].replaceWithCardBack();
                }
                boolArray[i][j] = false;
            }
        }
    }

    public boolean checkJQK(Card[][] array) {
        String[] suits = {"J", "Q", "K"};
        int matches = 0;
        for (int i = 0; i < array.length; i++) {
            for (int j = 0; j < array[i].length; j++) {
                for (int k = 0; k < suits.length; k++) {
                    if (cardGrid[i][j].getValue().equals(suits[k])) {
                        matches++;
                        suits[k] = null;
                    }
                }
            }
        }
        if (matches == 3) {
            return true;
        }
        return false;
    }

    public boolean isMovePossible() {
        for (int i = 0; i < cardGrid.length; i++) {
            for (int j = 0; j < cardGrid[i].length; j++) {
                for (int k = 0; k < cardGrid.length; k++) {
                    for (int l = 0; l < cardGrid[k].length; l++) {
                        if (returnTotal(cardGrid[i][j], cardGrid[k][l]) == 11) {
                            return true;
                        }
                    }
                }
            }
        }
        return checkJQK(cardGrid);
    }

    public void mousePressed(MouseEvent e) {
        Point p = e.getPoint();
        if (button.contains(p)) {
            deck = new Deck();
            deck.shuffleDeck();
            for (int x = 0; x < 3; x++) {
                for (int y = 0; y < 3; y++) {
                    cardGrid[x][y] = deck.drawCard();
                }
            }
        }
        int button = e.getButton();
        for (int y = 0; y < cardGrid.length; y++) {
            for (int x = 0; x < cardGrid[y].length; x++) {
                if (cardGrid[x][y].getHitbox().contains(p)) {
                    if (button == 1 || button == 3) {
                        selectedCards[x][y] = !selectedCards[x][y];
                        if ((returnTotal(cardGrid, selectedCards) == 11 && countTrueValues(selectedCards) == 2) || (checkJQK(cardGrid) && countTrueValues(selectedCards) == 3)) {
                            replaceCards(cardGrid, selectedCards);
                        }
                    }
                }
            }
        }
    }

    public void mouseReleased(MouseEvent e) { }
    public void mouseEntered(MouseEvent e) { }
    public void mouseExited(MouseEvent e) { }
    public void mouseClicked(MouseEvent e) { }
}