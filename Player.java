import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Scanner;

/*
  Player stores information about the player
*/
public class Player {

    private String name;
    private int codesAttempted;
    private int codesSolved;
    private int numberOfBulls;
    private int numberOfCows;
    private int numberOfGuesses;
    private int containsCows;
    private int containsBulls;

    /*
        Constructors
    */
    public Player(String name) {
        this.name = name;
        codesAttempted = 0;
        codesSolved = 0;
        numberOfBulls = 0;
        numberOfCows = 0;
        numberOfGuesses = 0;
        containsCows = 0;
        containsBulls = 0;
    }

    public void loadPlayer(String name) {
        File file = new File(name + ".txt");
        if (file.exists()) {
            try (Scanner scanner = new Scanner(file)) {
                while (scanner.hasNextLine()) {
                    String line = scanner.nextLine();
                    String[] tokens = line.split(": ");
                    if (tokens.length == 2) {
                        String field = tokens[0].trim();
                        String data = tokens[1].trim();
                        try {
                            switch (field) {
                                case "Username":
                                    this.name = data;
                                    break;
                                case "Codes attempted":
                                    this.codesAttempted = Integer.parseInt(data);
                                    break;
                                case "Codes solved":
                                    this.codesSolved = Integer.parseInt(data);
                                    break;
                                case "Bulls collected":
                                    this.numberOfBulls = Integer.parseInt(data);
                                    break;
                                case "Cows collected":
                                    this.numberOfCows = Integer.parseInt(data);
                                    break;
                            }
                        } catch (NumberFormatException e) {
                            System.err.println("Invalid number format in " + file.getName() + " for field: " + field);
                            // Skip this field but continue loading others
                        }
                    }
                }
            } catch (FileNotFoundException e) {
                System.err.println("Error loading player details: " + e.getMessage());
            }
        }
    }



    /*
        Getters
    */
    public String getName(){
        return this.name;
    }

    public int getCodesAttempted(){
        return codesAttempted;
    }

    public int getCodesSolved(){
        return codesSolved;
    }

    public int getNumberOfBulls(){
        return numberOfBulls;
    }

    public int getNumberOfCows(){
        return numberOfCows;
    }

    public int getNumberOfGuesses(){
        return numberOfGuesses;
    }

    public int getContainsBulls(){
      return containsBulls ;
    }

    public int getContainsCows(){
        return containsCows;
    }

    /*
        Setters
    */
    public void incrementCodesAttempted(){
        codesAttempted++;
    }
    public void incrementCodesSolved(){
        codesSolved++;
    }

    public void setNumberOfBulls(int value){
        numberOfBulls = value;
    }
    public void setNumberOfCows(int value){
        numberOfCows = value;
    }
    public void setName(String value){
        name = value;
    }
    public void setCodesAttempted(int value){
        codesAttempted = value;
    }
    public void setCodesSolved(int value){
        codesSolved = value;
    }

    public void updateBulls(){this.containsBulls++;}

    public void updateCows(){this.containsCows++;}

    public void updateGuesses(){
        numberOfGuesses++;
    }

    Boolean showStats(){
        if (this.getNumberOfGuesses() == 0){
            System.out.println("No stats to show as you have not played a game yet.");
            return false;
        }
        else {
            System.out.println("Username: " + this.getName());
            System.out.println("Codes Attempted: " + this.getCodesAttempted());
            System.out.println("Codes Solved: " + this.getCodesSolved());
            System.out.println("Number of Bulls: " + this.getNumberOfBulls());
            System.out.println("Number of Cows: " + this.getNumberOfCows());
            System.out.println("Number of Guesses: " + this.getNumberOfGuesses());
            System.out.println("Number of Bulls as % of guesses: " + ((double) this.getContainsBulls() / this.getNumberOfGuesses()) * 100 + "%");
            System.out.println("Number of Cows as % of guesses: " + ((double) this.getContainsCows() / this.getNumberOfGuesses()) * 100 + "%");
        }
        return true;
    }

    public void savePlayer() {
        SecretCode tmphiddenCode = new LettersCode();
        File fileReader = new File(name + ".txt");

        if(fileReader.exists()) {
            try {
                Scanner scanner = new Scanner(fileReader);
                boolean corrupt = false;

                while (scanner.hasNext() && corrupt == false) {
                    String[] split = scanner.nextLine().split(": ");
                    String identifier = split[0].trim();
                    String data = split[1].trim();

                    switch (identifier) {
                        case "Username":

                            break;
                        case "Hidden code":
                            tmphiddenCode.setHiddenCode(data);
                            break;
                        case "Codes attempted":
//                                tmpPlayer.setCodesAttempted(Integer.parseInt(data));
                            break;
                        case "Codes solved":
//                                tmpPlayer.setCodesSolved(Integer.parseInt(data));
                            break;
                        case "Bulls collected":
//                                tmpPlayer.setNumberOfBulls(Integer.parseInt(data));
                            break;
                        case "Cows collected":
//                                tmpPlayer.setNumberOfCows(Integer.parseInt(data));
                            break;
                        case "Game type":
                            tmphiddenCode.setType(data);
                            break;
                        default:
                            System.out.println("Error: corrupt file");
                            corrupt = true;
                            break;
                    }
                }

            } catch (FileNotFoundException err) {
                System.out.println("File not found so creating new one:  " + err.getMessage());
            }
        } else {
            tmphiddenCode.setHiddenCode("----");
            tmphiddenCode.setType("----");
        }

        try {
            FileWriter fileWriter = new FileWriter(name + ".txt");
            fileWriter.write("Username: " + name
                    + "\nHidden code: " + tmphiddenCode.getHiddenCode()
                    + "\nCodes attempted: " + codesAttempted
                    + "\nCodes solved: " + codesSolved
                    + "\nBulls collected: " + numberOfBulls
                    + "\nCows collected: " + numberOfCows
                    + "\nGame type: " + tmphiddenCode.getType());

            System.out.println("Player stats saved/updated.");

            fileWriter.close();
        } catch (IOException err) {
            System.out.println("Game could not be saved.");
            err.printStackTrace();
        }
    }

    @Override
    public String toString() {
        return this.name;  // Just return the player name
    }

}
