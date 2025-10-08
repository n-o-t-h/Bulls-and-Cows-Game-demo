import java.util.ArrayList;
import java.util.Random;

/*
    SecretCode is used to store the hidden code and what type the code is
    Classes that inherit from SecretCode deal with checking if the code
    is valid for the type
 */
public abstract class SecretCode {

    private String type;
    public String hiddenCode;
    public static Random rand;

    /*
        Constructors
    */
    public SecretCode(){
        rand = new Random();
    }

    /*
        Getters
    */
    public String getType(){
        return this.type;
    }

    public String getHiddenCode(){
        return this.hiddenCode;
    }


    /*
        Setters
    */
    public void setType(String type){
        this.type = type;
    }

    public void setHiddenCode(String hiddenCode){
        this.hiddenCode = hiddenCode;
    }



    public ArrayList<Integer> check(String guess){
        if(!isValidGuess(guess)){
            return null;
        }
        ArrayList<Integer> bullsAndCows = new ArrayList<>();
        int bulls = 0;
        int cows = 0;

        for(int i =0; i < hiddenCode.length(); i++){
            if(guess.charAt(i) == hiddenCode.charAt(i)){
                bulls++;
            } else if (hiddenCode.contains(String.valueOf(guess.charAt(i)))) {
                cows++;
            }
        }
        System.out.println("Bulls: " + bulls + " & Cows: " + cows);
        bullsAndCows.add(bulls);
        bullsAndCows.add(cows);

        return bullsAndCows;
    }

    /*
        Determines if a guess is valid for the type of code
    */
    abstract public boolean isValidGuess(String guess);


}
