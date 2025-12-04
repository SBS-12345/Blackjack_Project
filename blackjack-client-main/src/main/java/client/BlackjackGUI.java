package client;

import java.awt.Component;
import java.awt.Dialog;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

import javax.swing.DefaultListModel;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;

public class BlackjackGUI extends JFrame {
    private static final long serialVersionUID = 1L;

    private JButton hitButton;
    private JButton standButton;
    private JLabel dealerLabel;
    private JLabel playerLabel;
    private JLabel betLabel;
    private JLabel balanceLabel;
    private JLabel session;
    

    private String BASE_URL = "http://euclid.knox.edu:8080/api/blackjack";
    private String USERNAME = "sbshrestha";
    private String PASSWORD = "9d3fb85";
    private ClientConnecter clientConnecter;

    private CardPanel cardPanel;
    private Map<Card, ImageIcon> cardImages;
    private Random random = new Random();
    private UUID sessionId;
    private GameState state;
    private boolean firstHit;

    public BlackjackGUI() {
        setTitle("Blackjack Game");
        setSize(1000, 800);
        loadCards();
        // create and pass the buttons to the card panel
        // it will resize them and add them to the panel
        hitButton = new JButton("Hit");
        standButton = new JButton("Stand");
        dealerLabel = new JLabel("Dealer's Card Value: ");
        playerLabel = new JLabel("Player's Card Value: ");
        betLabel = new JLabel("Bet Amount: ");
        balanceLabel = new JLabel("Remaining Balance: ");
        session = new JLabel("UUID: ");

        cardPanel = new CardPanel(hitButton, standButton, cardImages, dealerLabel, playerLabel, betLabel, balanceLabel,
                                  session);
        setContentPane(cardPanel);

        // now set the action listeners for the hit/stand buttons
        hitButton.addActionListener(e -> {  
            System.out.println("Hit button clicked");

            try{
                
                if(firstHit){
                String input = JOptionPane.showInputDialog(this, "Enter your bet (multiple of 10; Minimum bet: 10):", 
                "Place Bet", JOptionPane.QUESTION_MESSAGE);

                if(input == null){
                    return;
                }
                int bet = Integer.parseInt(input.trim());

                if (bet < 10 || bet % 10 != 0 ){
                    JOptionPane.showMessageDialog(this, "Invalid Bet!!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                state = clientConnecter.placeBet(sessionId, bet);

                
                cardPanel.updateBetAmount(bet);
                cardPanel.updatePlayerValue(state.playerValue);
                cardPanel.updateBalanceAmount(state.balance);

                Card dealerFirstCard = getCard(state.dealerCards.get(0));
                int dealerFirstCardValue = cardValue(dealerFirstCard);
                cardPanel.updateDealerValue(dealerFirstCardValue);
            
                cardPanel.addPlayerCard(getCard(state.playerCards.get(0)));
                cardPanel.addPlayerCard(getCard(state.playerCards.get(1)));
                cardPanel.addDealerCard(getCard(state.dealerCards.get(0))); 
                cardPanel.addBackFaceCard();

                hitBlackJack(state.playerValue);

                disableStandButton();
                repaint();

                firstHit = false;
            } else {
                state = clientConnecter.hit(sessionId);

                String newCard = state.playerCards.get(state.playerCards.size() - 1);
                Card newPlayerCard = getCard(newCard);
                cardPanel.addPlayerCard(newPlayerCard);

                cardPanel.updatePlayerValue(state.playerValue);
                hitBlackJack(state.playerValue);

                repaint();

                if (state.gameOver) {
                    cardPanel.updateDealerValue(state.dealerValue);
                    if (state.dealerCards.size() > 1) {
                        for (int i = 1; i < state.dealerCards.size(); i++) {
                            cardPanel.addDealerCard(getCard(state.dealerCards.get(i)));
                        }
                        repaint();  
                }

                endGameResult();
                }
            }

            } catch (Exception ex){
                JOptionPane.showMessageDialog(this, "Error with Hit Button: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }          
            //List<Card> cards = List.of(Card.values());
            //cardPanel.addPlayerCard(cards.get(random.nextInt(cards.size())));
        });
        standButton.addActionListener(e -> {
            System.out.println("Stand button clicked");
            
            try{
                state = clientConnecter.stand(sessionId);
                cardPanel.clearDealerCards();
                
                for (String dealerCard : state.dealerCards){
                    cardPanel.addDealerCard(getCard(dealerCard));
                    }

                cardPanel.updateDealerValue(state.dealerValue);
                repaint();

                if (state.gameOver){
                    endGameResult();
                }

            } catch (Exception ex){
                JOptionPane.showMessageDialog(this, "Error with Stand Button: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
            //List<Card> cards = List.of(Card.values());
            //cardPanel.addDealerCard(cards.get(random.nextInt(cards.size())));
        });

        

        // client connecter to make API calls on the server
        clientConnecter = new ClientConnecter(BASE_URL, USERNAME, PASSWORD);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        addMenuBar();
        //TODO: keyboard shortcuts
        keyShortcuts();
        //TODO: mouse events

        cardPanel.setFocusable(true);
        cardPanel.requestFocusInWindow();
    }

    private void addMenuBar()
    {
        JMenuBar menuBar = new JMenuBar();
        this.setJMenuBar(menuBar);

        JMenu fileMenu = new JMenu("File");
        
        menuBar.add(fileMenu);
        addMenuItem(fileMenu, "Reconnect", () -> {
            reconnectSession();
        });
        addMenuItem(fileMenu, "New Game", () -> {
            startNewGame();
        });
        addMenuItem(fileMenu,"KeyBoard Shortcuts", () -> {
            shortcutInfo();
        });

    }

    // convert "THREE OF HEARTS" from server to Card.THREE_OF_HEARTS
    private Card getCard(String cardName) {
        return Card.valueOf(cardName.toUpperCase().replace(' ', '_'));
    }

    private void addMenuItem(JMenu menu, String name, Runnable action) {
        JMenuItem menuItem = new JMenuItem(name);
        menuItem.addActionListener(e -> action.run());
        menu.add(menuItem);
    }

    private void loadCards() {
        // Load card images and add them to the main panel
        // This is where you would implement the logic to load and display cards
        cardImages = new HashMap<>();
        for (Card card : Card.values()) {
            ImageIcon cardImage = new ImageIcon(getClass().getResource("/assets/" + card.getFilename()));
            cardImages.put(card, cardImage);
        }
    }

    public String showListPopup(String title, java.util.List<String> items) {
        String[] selectedItem = new String[1];
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), title, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setSize(300, 200);
        dialog.setLocationRelativeTo(this);

        JList<String> list = new JList<>(new DefaultListModel<>());
        DefaultListModel<String> model = (DefaultListModel<String>) list.getModel();
        for (String item : items) {
            model.addElement(item);
        }

        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) { // double click to select
                    selectedItem[0] = list.getSelectedValue();
                    dialog.dispose();
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(list);
        dialog.add(scrollPane);
        dialog.setVisible(true);

        return selectedItem[0];
    }

    // method to start new game
    public void startNewGame(){
        System.out.println("New Game clicked");
            try {
                state = clientConnecter.startGame();
                System.out.println(state);
                sessionId = state.sessionId;
                // TODO: use the game state to update the UI

                resetUI();

            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error starting new game: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
    }

    // method to reconnect to a pre-exisiting session
    public void reconnectSession(){
        System.out.println("Load clicked");
            try {
                List<SessionSummary> sessionSummaryList = clientConnecter.listSessions();

                List<String> options = new ArrayList<>();
                for (SessionSummary s : sessionSummaryList){
                    String session = "Session: " + s.sessionId + " | Balance: " + s.balance;
                    options.add(session);
                }

                String selected = showListPopup("Reconnect to Session", options);

                //String selectedId = selected.split(" \\| ")[0].split(": ")[1].trim();
                String[] str = selected.split("\\|");
                String sessionPart = str[0].trim();
                String selectedID = sessionPart.substring("Session: ".length()).trim();
                sessionId = UUID.fromString(selectedID);

                state = clientConnecter.resumeSession(sessionId);
                
                resetUI();               

                for (SessionSummary session : sessionSummaryList) {
                    System.out.println("Session ID: " + session.sessionId + ", Balance: " + session.balance);
                }
                
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error loading game: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
    }

    public void shortcutInfo(){
        JOptionPane.showMessageDialog(
                this,
                "Control + N -> New Game \n" +
                "Control + R -> Reconnect \n" +
                "Control + K -> KeyBoard ShortCuts \n" +
                "H -> Hit \n" +
                "S -> Stand \n",
                "",
                JOptionPane.INFORMATION_MESSAGE
            );
    }

    public int cardValue(Card card) { // code from ChatGpt, it is a helper method for me to get the value of the first
                                        // dealer card when hit is pressed as the state has the dealer card value to be null
        String name = card.name();

        if (name.startsWith("TWO")) return 2;
        if (name.startsWith("THREE")) return 3;
        if (name.startsWith("FOUR")) return 4;
        if (name.startsWith("FIVE")) return 5;
        if (name.startsWith("SIX")) return 6;
        if (name.startsWith("SEVEN")) return 7;
        if (name.startsWith("EIGHT")) return 8;
        if (name.startsWith("NINE")) return 9;
        if (name.startsWith("TEN") || name.startsWith("JACK") || name.startsWith("QUEEN") || name.startsWith("KING"))
            return 10;
        if (name.startsWith("ACE")) return 11; // or 1 depending on context

        return 0;
    }

    public void hitBlackJack(int playerValue){ // automatically forces stand after player hits blackjack
        if (playerValue == 21){
            try{
                state = clientConnecter.stand(sessionId);

                for (String dealerCard: state.dealerCards){
                    cardPanel.addDealerCard(getCard(dealerCard));
                }

                cardPanel.updateDealerValue(state.dealerValue);
                repaint();

                if(state.gameOver){
                    endGameResult();
                }
            } catch (Exception ex){
                JOptionPane.showMessageDialog(this, "Error with Hit Button: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public void endGameResult(){
         JOptionPane.showMessageDialog(this, "Round over: " + state.outcome, "Game Over", JOptionPane.INFORMATION_MESSAGE);

         int choice = JOptionPane.showOptionDialog(
            this,
            "Do you want to play another round in this session?",
            "Continue",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE,
            null,
            new String[]{"Continue", "New Game"},
            "Continue"
         );

         try {
            if (choice == JOptionPane.YES_OPTION){
                state = clientConnecter.newGame(sessionId);
            } else{
                state = clientConnecter.startGame();
                sessionId = state.sessionId;
            }

            resetUI();
         } catch (Exception ex){
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
         }
    }

    public void enableStandButton(){
        standButton.setEnabled(false);
    }

    public void disableStandButton(){
        standButton.setEnabled(true);
    }

    public void resetUI(){
        cardPanel.clearCards();
        cardPanel.clearFields();
        cardPanel.updateBalanceAmount(state.balance);
        cardPanel.updateSession(sessionId);
        enableStandButton();
        firstHit = true;
        repaint();
    }

    public void keyShortcuts(){
        cardPanel.addKeyListener(new KeyListener() {
            public void keyPressed(KeyEvent e){
                int keyCode = e.getKeyCode();
                int modifiers = e.getModifiersEx();

                if (keyCode == KeyEvent.VK_N && (modifiers & KeyEvent.CTRL_DOWN_MASK) != 0) {
                    startNewGame();
                }

                if (keyCode == KeyEvent.VK_R && (modifiers & KeyEvent.CTRL_DOWN_MASK) != 0) {
                    reconnectSession();
                }

                if (keyCode == KeyEvent.VK_K && (modifiers & KeyEvent.CTRL_DOWN_MASK) != 0) {
                    shortcutInfo();
                }
            }

            public void keyReleased(KeyEvent e){
                //Nothing
            }

            public void keyTyped(KeyEvent e){
                char k = e.getKeyChar();

                if (k == 'h'){
                    if(hitButton.isEnabled()){
                        hitButton.doClick();
                    }
                }

                if (k == 's'){
                    if(standButton.isEnabled()){
                        standButton.doClick();
                    }
                }
            }
        

        });
    }

    public static void main(String[] args) {
        BlackjackGUI gui = new BlackjackGUI();
        gui.setVisible(true);
    }
    
}
