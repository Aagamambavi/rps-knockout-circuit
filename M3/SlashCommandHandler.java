package M3;

/*
Challenge 2: Simple Slash Command Handler
-----------------------------------------
- Accept user input as slash commands
  - "/greet <name>" → Prints "Hello, <name>!"
  - "/roll <num>d<sides>" → Roll <num> dice with <sides> and returns a single outcome as "Rolled <num>d<sides> and got <result>!"
  - "/echo <message>" → Prints the message back
  - "/quit" → Exits the program
- Commands are case-insensitive
- Print an error for unrecognized commands
- Print errors for invalid command formats (when applicable)
- Capture 3 variations of each command except "/quit"
*/

import java.util.Scanner;

public class SlashCommandHandler extends BaseClass {
    private static String ucid = "ama346"; // <-- change to your UCID

    /*
     * UCID: ama346     Date: 10/15/2025
     * Plan: 
     * 1. We create a loop so that we can keep giving the program commands to run/execute. 
     * 2. Since it's not case sensitive, we can covert our user input into either case(for this we'll convert to lower).
     * 3. We check what command the user input is and do the output according to that. If it's any command other than /quit, we allow for more user inputs. 
     * 4. If the user input given is invalid, we give an error message. 
     */

    public static void main(String[] args) {
        printHeader(ucid, 2, "Objective: Implement a simple slash command parser.");

        Scanner scanner = new Scanner(System.in);

        // Can define any variables needed here
        String userInput;
        String userInputFormatted;

        while (true) {
            System.out.print("Enter command: ");
            // get entered text
            userInput = scanner.nextLine();
            userInputFormatted = userInput.toLowerCase();

            // check if greet
            //// process greet
            if(userInputFormatted.startsWith("/greet ")){
                String name = userInputFormatted.substring(7);
                System.out.println("Hello, " + name + "!");
            }
            // check if roll
            //// process roll
            //// handle invalid formats
            else if(userInputFormatted.startsWith("/roll ")){
                try {
                    String diceString = userInputFormatted.substring(6);
                    int dice = diceString.indexOf('d');
                    int numDice = Integer.parseInt(diceString.substring(0, dice));
                    int diceSide = Integer.parseInt(diceString.substring(dice + 1));

                    int diceTotal = 0;
                    for(int i = 0; i<numDice; i++){
                        int roll = (int)(Math.random() * diceSide) + 1;
                        diceTotal += roll;
                    }

                    System.out.println("Rolled " + diceString + " and got " + diceTotal + "!");
                } catch (Exception e) {
                    System.out.println("Invalid input of <num>, d, or <sides>");
                }
            }
            // check if echo
            //// process echo
            else if(userInputFormatted.startsWith("/echo ")){
                System.out.println(userInputFormatted.substring(6));
            }
            // check if quit
            //// process quit
            else if(userInputFormatted.startsWith("/quit")){
                System.out.println("End Program!");
                break;
            }
            // handle invalid commnads
            else{
                System.out.println("Incorrect command. Try another command!");
            }
        }

        printFooter(ucid, 2);
        scanner.close();
    }
}
