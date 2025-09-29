package M2;

public class Problem1 extends BaseClass {
    private static int[] array1 = {0,1,2,3,4,5,6,7,8,9};   
    private static int[] array2 = {9,8,7,6,5,4,3,2,1,0};
    private static int[] array3 = {0,0,1,1,2,2,3,3,4,4,5,5,6,6,7,7,8,8,9,9};
    private static int[] array4 = {9,9,8,8,7,7,6,6,5,5,4,4,3,3,2,2,1,1,0,0}; 
    private static void printOdds(int[] arr, int arrayNumber){
        // Only make edits between the designated "Start" and "End" comments
        printArrayInfo(arr, arrayNumber);

        // Challenge: Print odd values only in a single line separated by commas
        // Step 1: sketch out plan using comments (include ucid and date)
        // Step 2: Add/commit your outline of comments (required for full credit)
        // Step 3: Add code to solve the problem (add/commit as needed)
        System.out.print("Output Array: ");
        // Start Solution Edits
        /*
         * Step 1: Sketch out plan using comments:
         *         UCID: ama346    Date: 9/29/2025
         *      1. we need to loop through each number in the array and check whether or not the number is odd.
         *      2. To make sure the format is right, we create a boolean variable called isFirstODD and set it equal to true.
         *      3. We will use a for loop and start it from 0 with int i = 0 and keep going until i<the length of the array.
         *      4. If the value in the specefic spot of the array is odd and it's the first odd, then we print the odd number and set isFirstOdd to false.
         *      5. We keep doing this until the array is finished and for every additional odd number there is, we add a comma then the odd number.
         * Step 2: Steps commited
         * Step 3: Code:
         */

         boolean isFirstOdd = true;

         for(int i = 0; i<arr.length; i++){
            if(arr[i] % 2 != 0){
                if(!isFirstOdd){
                    System.out.print(", ");
                }
                System.out.print(arr[i]);
                isFirstOdd = false;
            }
         }

        // End Solution Edits
        System.out.println("");
        System.out.println("______________________________________");
    }
    public static void main(String[] args) {
        final String ucid = "ama346"; // <-- change to your UCID
        // no edits below this line
        printHeader(ucid, 1);
        printOdds(array1,1);
        printOdds(array2,2);
        printOdds(array3,3);
        printOdds(array4,4);
        printFooter(ucid, 1);
        
    }
}
