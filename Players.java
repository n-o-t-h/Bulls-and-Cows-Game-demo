import java.io.*;
import java.util.*;

public class Players {

    private ArrayList<String> playerFile;
    private ArrayList<Player> allPlayers;

    // constructor
    public Players(){
        playerFile = new ArrayList<>();
        allPlayers = new ArrayList<>();
        populatedAllPlayers();
        readPlayerFile();
    }

    // Helper Method
    private void readPlayerFile() {
        try {
            for(Player player : allPlayers) {

                File reader = new File(player + ".txt");
                Scanner scanner = new Scanner(reader);

                while (scanner.hasNextLine()) {
                    String line = scanner.nextLine();
                    playerFile.add(line);
                    System.out.println(line);

                }
                scanner.close();

            }
        } catch (FileNotFoundException err) {
            System.out.println("File not found: " + err.getMessage());
        }
    }

    // Helper Method
    private void populatedAllPlayers() {
        File dir = new File(".");
        File[] files = dir.listFiles((d, name) -> name.endsWith(".txt"));

        if (files != null) {
            for (File file : files) {
                String playerName = file.getName().replace(".txt", "");
                try {
                    Player player = new Player(playerName);
                    player.loadPlayer(playerName);
                    allPlayers.add(player);
                } catch (Exception e) {
                    System.err.println("Skipping corrupt player file: " + file.getName());
                    continue;
                }
            }
        }
    }

    public void addPlayer(Player p){
        playerFile.add(p.getName());
        allPlayers.add(p);

    }

    public void showLeaderboard() {
        int[] topTenNum = new int[10];
        String[] topTenUsr = new String[10];
        int score = 0;
        boolean foundFlag = false;

        for (Player player : allPlayers) {
            File file = new File(player + ".txt");
            try (Scanner scanner = new Scanner(file)) {
                while (scanner.hasNextLine()) {
                    String line = scanner.nextLine();
                    if (line.contains("Codes solved")) {
                        foundFlag = true;
                        String[] tokens = line.split(": ");
                        if (tokens.length >= 2) {
                            String data = tokens[1].trim();
                            try {
                                score = Integer.parseInt(data);
                                break;
                            } catch (NumberFormatException e) {
                                System.err.println("Invalid number format in " + file.getName() +
                                        " for field: Codes solved");
                                foundFlag = false;
                                break;
                            }
                        }
                    }
                }
            } catch (FileNotFoundException e) {
                System.err.println("Couldn't find " + player + "'s file. Can't include them in leaderboard");
                continue;
            }

            if (foundFlag) {
                if (topTenUsr[9] == null || score > topTenNum[9]) {
                    int i = 0;
                    while (i < 9 && score < topTenNum[i]) {
                        i++;
                    }
                    if (i < 10) {
                        for (int j = 9; j > i; j--) {
                            topTenNum[j] = topTenNum[j - 1];
                            topTenUsr[j] = topTenUsr[j - 1];
                        }
                        topTenNum[i] = score;
                        topTenUsr[i] = player.toString();
                    }
                }
            }
        }
        boolean foundAPlayer = false;
        System.out.println("Top 10 Codes solved");
        for (int i = 0; i < 10 && topTenUsr[i] != null; i++) {
            foundAPlayer = true;
            System.out.println((i + 1) + ". " + topTenUsr[i] + " --" + topTenNum[i]);
        }
        if(foundAPlayer == false){
            System.out.println("No players were found :(");
        }
    }
}
