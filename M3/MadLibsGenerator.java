package M3;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/*
Challenge 3: Mad Libs Generator (Randomized Stories)
-----------------------------------------------------
- Load a **random** story from the "stories" folder
- Extract **each line** into a collection (i.e., ArrayList)
- Prompts user for each placeholder (i.e., <adjective>) 
    - Any word the user types is acceptable, no need to verify if it matches the placeholder type
    - Any placeholder with underscores should display with spaces instead
- Replace placeholders with user input (assign back to original slot in collection)
*/

public class MadLibsGenerator extends BaseClass {
    private static final String STORIES_FOLDER = "M3/stories";
    private static String ucid = "ama346"; // <-- change to your ucid
    /*
     * UCID: ama346    Date: 10/15/2025
     * Plan: 
     * 1. One story from the stories folder will get randomly picked
     * 2. It will read through it. Line by line and put it into an arraylist
     * 3. For each placeholder found in the story like <noun> and <adjective>, it will ask to replace it with a word and we'll replace it. 
     * 4. once all the placeholders are replaced, it will print the story with the changes. 
     */

    public static void main(String[] args) {
        printHeader(ucid, 3,
                "Objective: Implement a Mad Libs generator that replaces placeholders dynamically.");

        Scanner scanner = new Scanner(System.in);
        File folder = new File(STORIES_FOLDER);

        if (!folder.exists() || !folder.isDirectory() || folder.listFiles().length == 0) {
            System.out.println("Error: No stories found in the 'stories' folder.");
            printFooter(ucid, 3);
            scanner.close();
            return;
        }
        List<String> lines = new ArrayList<>();
        // Start edits

        // load a random story file
        File[] files = folder.listFiles();
        int rand = (int)(Math.random() * files.length);
        File randomStory = files[rand];
        // parse the story lines
        try(Scanner storyScan = new Scanner(randomStory)){
            while(storyScan.hasNextLine()){
                lines.add(storyScan.nextLine());
            }
        }
        catch(Exception e){
            System.out.println("File not readable");
        }
        // iterate through the lines
        for(int i = 0; i<lines.size(); i++){
            String line = lines.get(i);

            // prompt the user for each placeholder (note: there may be more than one
        // placeholder in a line)
            while(line.contains("<") || line.contains(">")){
            int beginning = line.indexOf("<");
            int end = line.indexOf(">");
            String placeholder = line.substring(beginning, end+1);
            String prompt = placeholder.substring(1, placeholder.length()-1).replace("_", " ");
            System.out.println("Enter " + prompt + ": ");
            String userInput = scanner.nextLine();
            String start = line.substring(0, beginning);
            String finish = line.substring(end + 1);
            line = start + userInput + finish;
        }
        // apply the update to the same collection slot
        lines.set(i, line);
        }
        
        // End edits
        System.out.println("\nYour Completed Mad Libs Story:\n");
        StringBuilder finalStory = new StringBuilder();
        for (String line : lines) {
            finalStory.append(line).append("\n");
        }
        System.out.println(finalStory.toString());

        printFooter(ucid, 3);
        scanner.close();
    }
}
