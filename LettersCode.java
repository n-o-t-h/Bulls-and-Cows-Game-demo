import java.io.File;
import java.io.FileNotFoundException;
import java.util.*;
import java.util.ArrayList;

public class LettersCode extends SecretCode {

    /*
        Constructors
    */
    public LettersCode(){
        super.setType("Letters");
        super.hiddenCode = new String();
        genCode();
    }

    /*
        Generate random hiddenCode from WordBank.txt
        where WordBank8.txt is 15 lines long
    */
    private void genCode(){
        // Select a random line
        int ranSelect = rand.nextInt(15);

        // open file
        try {
            File file = new File("WordBank8.txt");
            Scanner scanner = new Scanner(file);
            int i = 0;
            while (scanner.hasNextLine() && i < ranSelect) {
                String line = scanner.nextLine();
                i++;
            }
            if (scanner.hasNextLine()) hiddenCode = scanner.nextLine();
            scanner.close();
        } catch (FileNotFoundException err) {
            hiddenCode = null;
            System.out.println("File not found: " + err.getMessage());
        }
    }

    public boolean isValidGuess(String guess){
        if(guess.length() != 8){
            System.out.println("Guess must be 8 letters long");
            return false;
        }

        // Set up 2 arrays to store used characters and when we print an error message for these characters
        ArrayList<Character> used = new ArrayList<>();
        ArrayList<Character> printed = new ArrayList<>();

        /*
            Check if the guess contains only numbers
            Check if the guess contains duplicates
            if the guess contains duplicates then the guess is not valid
            if the guess is not valid an appropriate error is printed
            if the guess is valid return true
        */
        boolean hasDuplicates = false;
        for(int i = 0; i < guess.length(); i++){
            if (guess.charAt(i) < 'a' || guess.charAt(i) > 'z' ){
                System.out.println("BullsAndCows: Guess must contain only letters");
                return false;
            }else {
                if(!used.contains(guess.charAt(i))){
                    used.add(guess.charAt(i));
                } else {
                    if(!printed.contains(guess.charAt(i))) {
                        System.out.println("BullsAndCows: Guess used \"" + guess.charAt(i) + "\" more than one time");
                        printed.add(guess.charAt(i));
                    }
                    hasDuplicates = true;
                }
            }
        }
        if (hasDuplicates){
            System.out.println("BullsAndCows: Guess must contain 8 unique letters");
            return false;
        }
        return true;
    }
}
