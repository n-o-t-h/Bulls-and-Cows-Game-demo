import java.io.*;
import java.util.ArrayList;
import java.util.Scanner;


/*
    Game class contains methods relating to the logic of the BullsAndCows game

    The class holds:
    the current Player
    the hidden code generated depending on the game type

 */
public class Game {
    private Player currentPlayer;
    private SecretCode hiddenCode;
    private String guess;
    private static Scanner scanner;
    public boolean keepPlaying = true;
    private gameStates currentStatus;
    private boolean[] hintGiven;

    private enum gameStates {
        login,
        inGame,
        selectingGame,
        exitGame,
    }

    /*
        Constructors
    */
    public Game() {
        this.currentPlayer = null;
        this.hiddenCode = null;
        scanner = new Scanner(System.in);
        hintGiven = new boolean[8];
        hintGiven_toFalse();
        currentStatus = gameStates.login;
    }

    public Game(String playerName) {
        this.currentPlayer = new Player(playerName);
        currentPlayer.loadPlayer(playerName);
        this.hiddenCode = null;
        scanner = new Scanner(System.in);
        hintGiven = new boolean[8];
        hintGiven_toFalse();
        currentStatus = gameStates.selectingGame;
    }

    // Helper method for setting hintGiven[] to false
    private void hintGiven_toFalse(){
        hintGiven = new boolean[8];
        for(int i = 0; i < 8; i++){
            hintGiven[i] = false;
        }
    }

    /*
        Getters
    */
    public Player getCurrentPlayer() {
        return this.currentPlayer;
    }

    public SecretCode getSecretCode() {
        return this.hiddenCode;
    }

    public String getGuess() {
        return guess;
    }

    /*
        Setters
        there is no setSecretCode() as that is done in requestCode()
    */
    public void setCurrentPlayer(Player player) {
        this.currentPlayer = player;
    }


    /*
        sets hiddenCode to be a type that inherits from SecretCode
        also increases currentPlayer's codes attempted
    */
    void requestCode(String code) throws ClassNotFoundException {
        if (code.equals("Numbers")) {
            hiddenCode = new NumbersCode();
        } else if (code.equals("Letters")) {
            hiddenCode = new LettersCode();
        } else {
            throw new ClassNotFoundException(code + "Code");
        }
        currentPlayer.incrementCodesAttempted();
    }


    /*
        Enter Guess is used to take in a users guess
        check the guess against hiddenCode
        and increment player stats
        returns true if the player guesses correctly
    */
    Boolean enterGuess() {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Enter a guess: ");

        String input = scanner.nextLine();
        input = input.toLowerCase();

        if (handleGameCommand(input)){
            return false;

        }

        guess = input;

        System.out.println("Your guess was: " + guess);
        System.out.println("DEV enterGuess: hiddenCode " + hiddenCode.getHiddenCode());

        ArrayList<Integer> bullsAndCows = hiddenCode.check(guess);

        if (bullsAndCows == null) {
            return false;
        } else {
            currentPlayer.updateGuesses();

            if (bullsAndCows.get(0) > 0) {
                currentPlayer.updateBulls();
            }
            if (bullsAndCows.get(1) > 0) {
                currentPlayer.updateCows();
            }

            currentPlayer.setNumberOfBulls(currentPlayer.getNumberOfBulls() + bullsAndCows.getFirst());
            currentPlayer.setNumberOfCows(currentPlayer.getNumberOfCows() + bullsAndCows.getLast());
            return bullsAndCows.getFirst() == 8;

        }
    }

    void saveGame(Scanner inputScanner) {

        File f = new File(getCurrentPlayer().getName() + ".txt");

        if (f.exists()) {
            System.out.println("Game save already exists, do you want to overwrite it? (Yes/No)");
            String answer = inputScanner.nextLine();

            if (answer.equalsIgnoreCase("No")) {
                System.out.println("Game not saved.");
                return;
            } else if (!answer.equalsIgnoreCase("Yes")) {
                System.out.println("Invalid input, try again");
                saveGame(inputScanner);
                return;
            }
        }

        try {
            FileWriter myWriter = new FileWriter(getCurrentPlayer().getName() + ".txt");
            myWriter.write("Username: " + getCurrentPlayer().getName()
                    + "\nHidden code: " + getSecretCode().getHiddenCode()
                    + "\nGame type: " + getSecretCode().getType());

            System.out.println("Game saved.");
            myWriter.close();
        } catch (IOException e) {
            System.out.println("Game could not be saved.");
            e.printStackTrace();
        }
    }

    void loadGame () {

        String hiddenString = "";
        File f = new File(getCurrentPlayer().getName() + ".txt");

        if (f.exists()) {

            try {
                Scanner scanner = new Scanner(f);
                boolean corrupt = false;

                while (scanner.hasNextLine() && (!corrupt)) {
                    String line = scanner.nextLine();
                    String[] split = line.split(": ");
                    String firstSplit = split[0].trim();
                    String secondSplit = split[1].trim();

                    if (firstSplit.equals("Username")) {
                        currentPlayer.setName(secondSplit);
                    }

                    else if (firstSplit.equals("Hidden code")) {
                        if (hiddenCode == null) {
                            hiddenCode = new NumbersCode();
                        }
                        hiddenCode.setHiddenCode(secondSplit);
                        hiddenString = hiddenCode.getHiddenCode();
                    }

                    else if (firstSplit.equals("Game type")) {
                        if (secondSplit.equals("Numbers")) {
                            hiddenCode = new NumbersCode();
                            hiddenCode.setHiddenCode(hiddenString);

                        }

                        else {
                            hiddenCode = new LettersCode();
                            hiddenCode.setHiddenCode(hiddenString);

                        }
                    }

                    else if (firstSplit.equals("Codes attempted")
                            || firstSplit.equals("Codes solved")
                            || firstSplit.equals("Bulls collected")
                            || firstSplit.equals("Cows collected")) {}

                    else {
                        System.out.println("Error, corrupt file");
                        corrupt = true;
                    }
                }
                System.out.println("Game loaded.");
                currentStatus = gameStates.inGame;
                scanner.close();

            } catch (FileNotFoundException err) {
                System.out.println("File not found: " + err.getMessage());
            }
        } else {
            System.out.println("No saved game found");
        }

    }

//    private void loadGame(){
//        File file = new File(getCurrentPlayer().getName() + ".txt");
//        boolean gameToLoad = false;
//        String hiddenCode = null;
//        String gameType = null;
//        if (!file.exists()){
//            boolean isCorrupt = false;
//
//            ArrayList<String[]> lines = new ArrayList<>();
//            while(scanner.hasNextLine()){
//                lines.add(scanner.nextLine().split(": "));
//            }
//            if(lines.size() != 7){
//                isCorrupt = true;
//            }
//            for (int i = 0; i < lines.size() && !isCorrupt; i++){
//                String[] line = lines.get(i);
//                if (line.length != 2){
//                    isCorrupt = true;
//                }else if (i == 0){
//                    if ( !(line[0].equals("Username") && line[1].equals(getCurrentPlayer().getName())) ){
//                        isCorrupt = true;
//                    }
//                }else if (i == 1){
//                    if ( (line[0].equals("Hidden Code") && !line[1].equals("----")) ){
//
//                    }
//                }
//            }
//        }
//    }

    void showSolution(){
        System.out.println("You surrendered! The hidden code was: " + hiddenCode.getHiddenCode());
        //Below is copying !exit so that it exits the game when you've surrendered so if that changes then change this
        currentPlayer.savePlayer();
        System.out.println("Exiting Game... Goodbye!");
        currentStatus = gameStates.exitGame;
    }

    void getHint() {
        System.out.println("DEV: Last guess is : " + guess);
        System.out.println("DEV: hidden code is: " + hiddenCode.getHiddenCode());
        boolean possibleHint = false;
        for (int i = 0; i <hiddenCode.getHiddenCode().length();i++){
            if (!hintGiven[i]) {
                possibleHint = true;
                if (guess.charAt(i) != hiddenCode.getHiddenCode().charAt(i)) {
                    //print as hint
                    System.out.println("Character at position " + (i + 1) + " is: " + hiddenCode.getHiddenCode().charAt(i));
                    hintGiven[i] = true;
                    return;
                }
            }
        }

        if(possibleHint){
            System.out.println("Considering all previous hints and the last guess - no more hints to give");
        } else {
            System.out.println("The hidden code has been completely revealed through previous guesses");
        }
    }

    void loadPlayer(){}

    void playGame(){
        login();
        makeSelection();
        /*
            Enter main game loop of guessing and getting feedback
         */
        currentStatus = gameStates.inGame;
        Boolean guessedCorrect = false;
        while(!guessedCorrect && currentStatus == gameStates.inGame) {
            System.out.println();
            System.out.println("Hidden Code: ********");
            guessedCorrect = this.enterGuess();
        }
        if (guessedCorrect) {
            this.getCurrentPlayer().incrementCodesSolved();
            showCongrats();
            hintGiven_toFalse();
        }
    }

        boolean getStats () {
            return currentPlayer.showStats();
        }


    private void makeSelection(){
        currentStatus = gameStates.selectingGame;
        /*
            Only move on after the Player has selected a valid game type to play
            The player makes selection by typing in a number to keep selection
            as simple as possible
         */
        while(currentStatus == gameStates.selectingGame){
            System.out.println("Type !help to print available commands.");
            System.out.println("Select the number of the type of game to play (1 or 2)");
            System.out.println("1: Numbers");
            System.out.println("2: Letters");
            System.out.print("> ");

            /*
                Check to see if the player has input an Int
             */
            String selection;
            if (scanner.hasNextLine()){
                selection = scanner.nextLine();
            } else {
                System.out.println("Invalid input");
                scanner.next();
                continue;
            }

            /*
                Select the option entered by the player
             */
            if (selection.equals("1")){
                try {
                    this.requestCode("Numbers");
                    currentStatus = gameStates.inGame;
                } catch (ClassNotFoundException err){
                    System.err.println("Class \"" + err.getMessage() + "\" not found");
                }
            } else if (selection.equals("2")){
                try {
                    this.requestCode("Letters");
                    /*
                        This if statement is needed to account for the cases where the
                        player selects to play with a letter code but there is no word file
                        found and as such no game should be played
                     */
                    if (this.getSecretCode().getHiddenCode() == null){
                        System.exit(1);
                    } else {
                        currentStatus = gameStates.inGame;
                    }
                } catch (ClassNotFoundException err){
                    System.err.println("Class \"" + err.getMessage() + "\" not found");
                }

                /*
                    If we make it this far then the player has entered an invalid number
                */
            } else if (handleSelectingCommand(selection)) {
                    continue;
            } else {
                System.out.println("BullsAndCows: Invalid Option");
            }
        }
    }

    private void showCongrats(){
        /*
            Print the winning message along with the stats accumulated by the player
         */
        System.out.println("----------------");
        System.out.println("Congratulations You Won!");
        System.out.println("The hidden code was \""+ this.getSecretCode().getHiddenCode() + "\"");
        System.out.println("Name: " + this.getCurrentPlayer().getName());
        System.out.println("Codes attempted: " + this.getCurrentPlayer().getCodesAttempted());
        System.out.println("Codes solved: " + this.getCurrentPlayer().getCodesSolved());
        System.out.println("Bulls collected: " + this.getCurrentPlayer().getNumberOfBulls());
        System.out.println("Cows collected: " + this.getCurrentPlayer().getNumberOfCows());
        System.out.println("----------------");
        System.out.println();
        currentStatus = gameStates.selectingGame;
    }

    public String gameStatus(){
        return currentStatus.name();
    }

    private void login() {
        while (this.currentStatus == gameStates.login){
            System.out.println("Create an account or login");
            System.out.print("> ");
            String input = scanner.nextLine();
            if (!input.contains(" ")){
                File file = new File(input + ".txt");
                currentPlayer = new Player(input);
                if (file.exists()) {
                    System.out.println(currentPlayer.getName() + " file found: Logging in");
                    loadPlayer();
                }else {
                    System.out.println("No player file found : Signing in ");

                }
                System.out.println();
                currentStatus = gameStates.selectingGame;
            }else {
                System.out.println("Username cannot contain spaces");
            }

        }
    }

    private boolean handleGameCommand(String input){

        if (input.equals("!save")){
            saveGame(scanner);

        }else if (input.equals("!load")){
            try {
                loadGame();
            } catch (Exception e) {
                System.out.println("No saved game found.");
            }
        } else if (input.equals("!exit")) {
            currentPlayer.savePlayer();
            System.out.println("Exiting Game... Goodbye!");
            keepPlaying = false;
        } else if (input.equals("!help")) {
            System.out.println("Available commands are:");
            System.out.println("!help - shows all available commands");
            System.out.println("!stats - displays your gameplay statistics");
            System.out.println("!surrender - displays the hidden num and ends game");
            System.out.println("!save - saves current game");
            System.out.println("!load - loads saved game if there is one");
            System.out.println("!exit - saves your stats and exits the program");
            System.out.println("!hint - reveals a character from the hidden code");
            System.out.println("!leaderboard - shows something cool ----");

        } else if (input.equals("!surrender")) {
            showSolution();

        } else if (input.equals("!hint")) {
            getHint();

        } else if (input.equals("!leaderboard")) {
            // call showLeaderboard()
            System.out.println("Prints leaderboard");

        } else if (input.equals("!stats")) {
            try {
                getStats();
            } catch (Exception e) {
                System.out.println("No games played yet.");
            }
        } else {
            return false;
        }
        return true;
    }

    private boolean handleSelectingCommand(String input){

        if (input.equals("!load")){
            try {
                loadGame();
            } catch (Exception e) {
                System.out.println("No saved game found.");
            }
        } else if (input.equals("!exit")) {
            currentPlayer.savePlayer();
            System.out.println("Exiting Game... Goodbye!");
            currentStatus = gameStates.exitGame;
        } else if (input.equals("!help")) {
            System.out.println("Available commands are:");
            System.out.println("!help - shows all available commands");
            System.out.println("!stats - displays your gameplay statistics");
            System.out.println("!load - loads saved game if there is one");
            System.out.println("!exit - saves your stats and exits the program");
            System.out.println("!leaderboard - shows something cool ----");

        } else if (input.equals("!stats")) {
            try {
                getStats();
            } catch (Exception e) {
                System.out.println("No games played yet.");
            }

        } else if (input.equals("!leaderboard")) {
            // call showLeaderboard()
            System.out.println("Prints leaderboard");
        } else {
            return false;
        }
        return true;
    }
}
