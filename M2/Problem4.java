package M2;

public class Problem4 extends BaseClass {
    private static String[] array1 = { "hello world!", "java programming", "special@#$%^&characters", "numbers 123 456",
            "mIxEd CaSe InPut!" };
    private static String[] array2 = { "hello world", "java programming", "this is a title case test",
            "capitalize every word", "mixEd CASE input" };
    private static String[] array3 = { "  hello   world  ", "java    programming  ",
            "  extra    spaces  between   words   ",
            "      leading and trailing spaces      ", "multiple      spaces" };
    private static String[] array4 = { "hello world", "java programming", "short", "a", "even" };

    private static void transformText(String[] arr, int arrayNumber) {
        // Only make edits between the designated "Start" and "End" comments
        printArrayInfoBasic(arr, arrayNumber);

        // Challenge 1: Remove non-alphanumeric characters except spaces
        // Challenge 2: Convert text to Title Case
        // Challenge 3: Trim leading/trailing spaces and remove duplicate spaces
        // Result 1-3: Assign final phrase to `placeholderForModifiedPhrase`
        // Challenge 4 (extra credit): Extract up to middle 3 characters when possible (beginning starts at middle of phrase excluding the first and last characters),
        // assign to 'placeholderForMiddleCharacters'
        
        // if not enough characters assign "Not enough characters"
 
        // Step 1: sketch out plan using comments (include ucid and date)
        // Step 2: Add/commit your outline of comments (required for full credit)
        // Step 3: Add code to solve the problem (add/commit as needed)
        String placeholderForModifiedPhrase = "";
        String placeholderForMiddleCharacters = "";
        
        for(int i = 0; i <arr.length; i++){
            // Start Solution Edits
            /*
             * UCID: ama346    Date:9/26/2025
             * Step 1: 
             *         1. First we need to remove the non-alphanumeric characters so I will use .replaceall
             *            In that I will use "[^a-zA-Z0-9 ]" to remove them
             *         2. Then I will remove the multiple spaces to one space by .replaceall and using \\s+
             *         3. Then I will split the string and use a for loop to then fix the Title Case using different commands
             *         4. Then I'll put it in the placeholderForModifiedPhrase variable.
             * Step 2: Steps on solving problem commited
             * Step 3: Code
             */
            String str = arr[i];
            String removechars = str.replaceAll("[^a-zA-Z0-9 ]", "");
            String trimspaces = removechars.trim().replaceAll("\\s+", " ");

            String[] words = trimspaces.split(" ");

            String titleCase = "";

            for(int x = 0;x<words.length;x++){
                String word = words[x];
                if(!word.isEmpty()){
                    String firstLetter = word.substring(0,1).toUpperCase();
                    String remainingWord = word.substring(1).toLowerCase();
                    titleCase += firstLetter + remainingWord + " ";
                }
            }
            placeholderForModifiedPhrase = titleCase.trim();
            
             // End Solution Edits
            System.out.println(String.format("Index[%d] \"%s\" | Middle: \"%s\"",i, placeholderForModifiedPhrase, placeholderForMiddleCharacters));
        }

       

        
        System.out.println("\n______________________________________");
    }

    public static void main(String[] args) {
        final String ucid = "ama346"; // <-- change to your UCID
        // No edits below this line
        printHeader(ucid, 4);

        transformText(array1, 1);
        transformText(array2, 2);
        transformText(array3, 3);
        transformText(array4, 4);
        printFooter(ucid, 4);
    }

}
