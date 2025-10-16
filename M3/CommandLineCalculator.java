package M3;

/*
Challenge 1: Command-Line Calculator
------------------------------------
- Accept two numbers and an operator as command-line arguments
- Supports addition (+) and subtraction (-)
- Allow integer and floating-point numbers
- Ensures correct decimal places in output based on input (e.g., 0.1 + 0.2 → 1 decimal place)
- Display an error for invalid inputs or unsupported operators
- Capture 5 variations of tests
*/

/*
 * UCID: ama346    Date: 10/15/2025
 * Plan: 
 *  1. we set up 3 command line responses in variables. 2 for the numbers and 1 for the operator. 
 *  2. We convert the 2 variables for numbers from string to double
 *  3. For the operator, we first have to make sure it's correct by seeing if it's "+" or "-"
 *  4. Now we do the operation based on the operator and keep the result the same decimal points as the input. (We have to make sure the operator is right.)
 */

public class CommandLineCalculator extends BaseClass {
    private static String ucid = "ama346"; // <-- change to your ucid

    public static void main(String[] args) {
        printHeader(ucid, 1, "Objective: Implement a calculator using command-line arguments.");

        if (args.length != 3) {
            System.out.println("Usage: java M3.CommandLineCalculator <num1> <operator> <num2>");
            printFooter(ucid, 1);
            return;
        }

        try {
            System.out.println("Calculating result...");
            // extract the equation (format is <num1> <operator> <num2>)
            double num1 = Double.parseDouble(args[0]);
            String operator = args[1];
            double num2 = Double.parseDouble(args[2]);
            double result;

            // check if operator is addition or subtraction
            if(operator.equals("+")){
                result = num1 + num2;
            }
            else if(operator.equals("-")){
                result = num1 - num2;
            }
            else{
                System.out.println("Wrong operator. Please try again with '+' or '-'");
                printFooter(ucid, 1);
                return;
            }

            // check the type of each number and choose appropriate parsing

            int decimal1 = 0;
            if(args[0].contains(".")){
                decimal1 = args[0].length()-args[0].indexOf('.')-1;
            }

            int decimal2 = 0;
            if(args[2].contains(".")){
                decimal2 = args[2].length()-args[2].indexOf('.')-1;
            }
            int maxDecimal = Math.max(decimal1, decimal2);

            // generate the equation result (Important: ensure decimals display as the
            // longest decimal passed)
            // i.e., 0.1 + 0.2 would show as one decimal place (0.3), 0.11 + 0.2 would shows
            // as two (0.31), etc
            String resultFormat = String.format("Result: %." + maxDecimal + "f", result);
            System.out.println(resultFormat);

            

        } catch (Exception e) {
            System.out.println("Invalid input. Please ensure correct format and valid numbers.");
        }

        printFooter(ucid, 1);
    }
}
