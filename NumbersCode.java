import java.util.ArrayList;

public class NumbersCode extends SecretCode {

    /*
        Constructors
    */
    public NumbersCode() {
        super.setType("Numbers");
        super.hiddenCode = new String();
        genCode();
    }

    /*
        Generate a hiddenCode consisting of 8 unique numbers
        the hiddenCode is stored as a String
    */
    private void genCode(){
        ArrayList<Integer> available = new ArrayList<>();
        for (int i = 0; i < 10;i++) {
            available.add(i);
        }
        StringBuilder temp = new StringBuilder();
        for(int i = 0; i < 8;i++){
            int randNum = rand.nextInt(available.size());
            temp.append(available.get(randNum));
            available.remove(randNum);
        }
        hiddenCode = temp.toString();
    }

    /*
        Implements abstract isValidGuess and checks
        if the guess is of valid length and contains valid characters
        returns true if the guess is valid
    */
    public boolean isValidGuess(String guess){
        // Check the length
        if(guess.length() != 8){
            System.out.println("Guess must be 8 numbers long");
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
            if (guess.charAt(i) < '0' || guess.charAt(i) > '9' ){
                System.out.println("BullsAndCows: Guess must contain only numbers");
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
            System.out.println("BullsAndCows: Guess must contain 8 unique numbers");
            return false;
        }
        return true;
    }
}
