package client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.util.UUID;

import java.awt.Color;
import java.awt.Graphics;

public class CardPanel extends JPanel 
{
    private static final long serialVersionUID = 1L;

    private JButton hitButton;
    private JButton standButton;

    private UUID sessionID;

    // add label to showcase dealer, player, bet amount, remaining balance and sessionID
    private JLabel dealerLabel;
    private JLabel playerLabel;
    private JLabel betLabel;
    private JLabel balanceLabel;
    private JLabel session;

    private List<Card> dealerCards = new ArrayList<>();
    private List<Card> playerCards = new ArrayList<>();
    private Map<Card, ImageIcon> cardImages;
    //private Random random;

    public CardPanel(JButton hitButton, JButton standButton, Map<Card, ImageIcon> cardImages, JLabel dealerLabel, 
                    JLabel playerLabel, JLabel betLabel, JLabel balanceLabel, JLabel session)
    {
        this.hitButton = hitButton;
        this.standButton = standButton;
        this.dealerLabel = dealerLabel;
        this.playerLabel = playerLabel;
        this.betLabel = betLabel;
        this.balanceLabel = balanceLabel;
        this.session = session;
        this.cardImages = cardImages;

        // null layout manager is absolute positioning
        setLayout(null);
        setBackground(Color.GREEN.darker());

        //loadCards();

        // add a hit and stand button
        // the actual click handler is defined in the BlackjackGUI class
        hitButton.setBounds(350, 600, 100, 60);
        hitButton.setFont(hitButton.getFont().deriveFont(16f)); 
        add(hitButton);
        
        standButton.setBounds(500, 600, 100, 60);
        standButton.setFont(standButton.getFont().deriveFont(16f)); 
        add(standButton);

        balanceLabel.setBounds(410, 665, 250, 50);
        balanceLabel.setFont(balanceLabel.getFont().deriveFont(18f)); 
        add(balanceLabel);

        dealerLabel.setBounds(20, 10, 200, 50);
        dealerLabel.setFont(dealerLabel.getFont().deriveFont(16f)); 
        add(dealerLabel);

        playerLabel.setBounds(20, 280, 200, 50);
        playerLabel.setFont(playerLabel.getFont().deriveFont(16f)); 
        add(playerLabel);

        betLabel.setBounds(775, 280, 150, 50);
        betLabel.setFont(betLabel.getFont().deriveFont(16f)); 
        add(betLabel);

        session.setBounds(700, 720, 350,20);
        session.setFont(session.getFont().deriveFont(12f));
        add(session);

    }

    public void clearCards() {
        dealerCards.clear();
        playerCards.clear();
    }

    public void addDealerCard(Card card) {
        dealerCards.add(card);
    }

    public void addPlayerCard(Card card) {
        playerCards.add(card);
    }

    // update methods for each text label

    public void updatePlayerValue(int value){
        playerLabel.setText("Player's Card Value: " + value);
    }

    public void updateDealerValue(int value){
        dealerLabel.setText("Dealer's Card Value: " + value);
    }

    public void updateBetAmount(int value){
        betLabel.setText("Bet Amount: " + value);
    }

    public void updateBalanceAmount(int value){
        balanceLabel.setText("Remaining Balance: " + value);
    }

    public void updateSession(UUID sessionID){
        session.setText("UUID: " + sessionID);
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);

        int x = 100;
        int y = 100;
        // dealer cards
        for (Card card : dealerCards) {
            // Draw dealer cards
            //System.out.println("Drawing dealer card: " + card);
            ImageIcon cardImage = cardImages.get(card);
            if (cardImage != null) {
                System.out.println("Drawing dealer card: " + card);
                g.drawImage(cardImage.getImage(), x, y, null);
                x += cardImage.getIconWidth() + 10; 
            }
        }

        // player cards
        x = 100; 
        y = 400;
        for (Card card : playerCards) {
            System.out.println("Drawing player card: " + card);
            // Draw player cards
            ImageIcon cardImage = cardImages.get(card);
            if (cardImage != null) {
                g.drawImage(cardImage.getImage(), x, y, null);
                x += cardImage.getIconWidth() + 10; 
            }
        }
    }

    public void addBackFaceCard(){
        dealerCards.add(Card.BACK);
    }

    public void clearFields() {
        playerLabel.setText("Player's Card Value: ");
        dealerLabel.setText("Dealer's Card Value: ");
        betLabel.setText("Bet Amount: ");
    }        


    public void clearDealerCards() {
        dealerCards.clear();
    }

    
}
