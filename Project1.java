import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Scanner;
import java.util.Stack;

class Project1 {
    static int[][] goalConfig = {{0, 1, 2}, {3, 4, 5}, {6, 7, 8}};

    /*
    * Contains information about a given puzzle configuration
    */
    public static class Puzzle implements Comparable<Puzzle> {
        int row;
        int col;
        int gCost;
        int hCost;
        int fCost;
        int[][] puzzle;
        Puzzle parent;

        Puzzle(int[][] puzzle, int row, int col, int gCost, int hCost, Puzzle parent) {
            this.row = row;
            this.col = col;
            this.gCost = gCost;
            this.hCost = hCost;
            this.fCost = gCost + hCost;
            this.puzzle = puzzle;
            this.parent = parent;
        }
        // Comparator to fix PriorityQueue issues
        @Override
        public int compareTo(Puzzle obj) {
            return Integer.compare(this.fCost, obj.fCost);
        }
    }

    /*
    * Given a puzzle state, adds numbers to String in order to create a puzzle
    *  key to be used with HashMap.
    */
    public static String puzzleKey(int[][] puzzle) {
        StringBuilder sb = new StringBuilder(9);
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                sb.append(puzzle[r][c]);
            }
        }
        return sb.toString();
    }

    /*
    * Given a puzzle configuration, checks whether the puzzle can be solved.
    * Puzzle can be solved if the number of inversions is even.
    * Returns true if puzzle can be solved, false otherwise.
    */
    public static boolean checkPuzzleValidity(int[][] puzzle) {
        int n = 0;
        int inversionCount = 0;
        int[] numOrder = new int[9];

        // Add puzzle values to the array in order
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                numOrder[n] = puzzle[r][c];
                n++;
            }
        }
        // Check the number of inversions for puzzle state
        for (int i = 0; i < 9; i++) {
            for (int j = i + 1; j < 9; j++) {
                if (numOrder[i] > 0 && numOrder[j] > 0 && numOrder[i] > numOrder[j]) {
                    inversionCount++;
                }
            }
        }
        // Odd number of conversions is not solvable
        if (inversionCount % 2 == 1) {
            return false;
        }
        return true;
    }

    /*
    * Checks given puzzle configuration against goal state.
    * Returns true if puzzle is solved, false otherwise.
    */
    public static boolean isSolved(int[][] puzzle) {
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                if (puzzle[r][c] != goalConfig[r][c]) {
                    return false;
                }
            }
        }
        return true;
    }

    /*
    * Calculates the Manhattan Distance for the current puzzle state. (h2)
    * Returns the total distance of each number to its goal position.
    */
    public static int calculateDistance(int[][] puzzle) {
        int distance = 0;
        int rDist;
        int cDist;
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                if (puzzle[r][c] != 0) {
                    rDist = (puzzle[r][c]) / 3;
                    cDist = (puzzle[r][c]) % 3;
                    // Add vertical and horizontal distance for each number
                    distance += Math.abs(r - rDist) + Math.abs(c - cDist);
                }
            }
        }
        return distance;
    }

    /*
    * Given a puzzle configuration, counts the number of tiles in the wrong position. (h1)
    * Returns the number of misplaced numbers.
    */
    public static int getNumMismatches(int[][] puzzle) {
        int numMismatched = 0;
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                if (puzzle[r][c] != goalConfig[r][c]) {
                    numMismatched++; // h1 --> the number of misplaced tiles
                }
            }
        }
        return numMismatched;
    }

    /*
    * Given a puzzle configuration, finds the row and column of 0.
    * Returns an array containing the row and column of 0.
    */
    public static int[] findZeros(int[][] puzzle) {
        int[] zeros = new int[2];
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                if (puzzle[r][c] == 0) {
                    zeros[0] = r; // First index contains row
                    zeros[1] = c; // Second index contains column
                }
            }
        }
        return zeros;
    }

    /*
    * Given a current puzzle configuration and source and destination coordinates (row and column),
    *  switches the two values at the source and destination coordinates (0 and some other number).
    * Returns the new 2D array post-swap.
    */
    public static int[][] makeMove(int[][] puzzle, int srcRow, int srcCol, int destRow, int destCol) {
        int[][] moved = new int[3][3];
        // Copy puzzle contents into new array
        for (int r = 0; r < 3; r++) {
            System.arraycopy(puzzle[r], 0, moved[r], 0, 3);
        }

        // Swap position of 0 and number at row2, col2
        moved[srcRow][srcCol] = moved[destRow][destCol];
        moved[destRow][destCol] = 0;
        
        return moved;
    }

    /*
    * Prints the provided puzzle configuration in a 3x3 format with spaces
    *  between numbers for readability.
    */
    public static void printPuzzle(int[][] puzzle) {
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                System.out.print(puzzle[r][c] + " ");
            }
            System.out.println();
        }
        System.out.println();
    }

    /*
    * Generates a random puzzle containing numbers 0-8 in a 3x3 format.
    * If the generated puzzle is unable to be solved, the method calls itself
    *  again and generates a new puzzle.
    */
    public static int[][] genRandomPuzzle() {
        int n = 0;
        ArrayList<Integer> numPool = new ArrayList<>();
        int[][] randomPuzzle = new int[3][3];

        // Add numbers 0-8 to ArrayList
        for (int i = 0; i < 9; i++) {
            numPool.add(i);
        }

        // Shuffle numbers (random generation)
        Collections.shuffle(numPool);

        // Add shuffled numbers to 2D array
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                randomPuzzle[r][c] = numPool.get(n);
                n++;
            }
        }
        // Generate new puzzle if invalid
        if (!checkPuzzleValidity(randomPuzzle)) {
            randomPuzzle = genRandomPuzzle();
        }

        return randomPuzzle;
    }

    /*
    * Solves a single test puzzle, either random or user-entered.
    */
    public static void singleTest() {
        int row;
        int col;
        int hVal = 0;
        int count = 0;
        int h1Cost = 0;
        int h2Cost = 0;
        int puzzleType;
        int functionType;
        int[] zeroPos = new int[2];
        Scanner scan = new Scanner(System.in);
        boolean validAnswer = false;
        int[][] puzzle = new int[3][3];
        int[][] nextMove = new int[3][3];
        PriorityQueue<Puzzle> puzzleQueue = new PriorityQueue<>();
        Map<String, Integer> bestMove = new HashMap<>();

        System.out.println("Please select a puzzle type: \n[1] Random\n[2] User-entered");
        puzzleType = scan.nextInt();

        if (puzzleType == 1 || puzzleType == 2) {
            validAnswer = true;
        }
        while (validAnswer == false) {
            System.out.println("Invalid answer. Please enter 1 or 2.");
            puzzleType = scan.nextInt();
            if (puzzleType == 1 || puzzleType == 2) {
                validAnswer = true;
            }
        }

        if (puzzleType == 1) { // Randomly generated puzzle
            puzzle = genRandomPuzzle();
        }
        else { // User-entered puzzle
            System.out.println("Please enter puzzle:");
            for (int r = 0; r < 3; r++) {
                for (int c = 0; c < 3; c++) {
                    puzzle[r][c] = scan.nextInt();
                }
            }
        }

        System.out.println("Choose an H function: \n[1] h(1)\n[2] h(2)");
        functionType = scan.nextInt();

        if (functionType == 1 || functionType == 2) {
            validAnswer = true;
        }
        while (validAnswer == false) {
            System.out.println("Invalid answer. Please enter 1 or 2.");
            functionType = scan.nextInt();
            if (functionType == 1 || functionType == 2) {
                validAnswer = true;
            }
        }

        // Print out initial puzzle configuration
        System.out.println("Puzzle: ");
        printPuzzle(puzzle);

        zeroPos = findZeros(puzzle);

        // Initialize new Puzzle
        Puzzle initialState = new Puzzle(puzzle, zeroPos[0], zeroPos[1], 0, calculateDistance(puzzle), null);

        // Check whether puzzle is valid / solvable
        if (checkPuzzleValidity(puzzle) == false) {
            System.out.println("Puzzle cannot be solved.");
        }
        else { // Only start if valid puzzle - will not enter loop if puzzleQueue is empty
            bestMove.put(puzzleKey(puzzle), 0);
            puzzleQueue.add(initialState);
        }

        Puzzle goalState = null;

        long startTime = System.nanoTime(); // Notate start time

        // Continue making moves until goal state is achieved and queue is emptied
        while (!puzzleQueue.isEmpty()) {
            // Set current state to best state in priority queue
            Puzzle currentState = puzzleQueue.poll();
            String currentKey = puzzleKey(currentState.puzzle); // Create key for current state

            if (currentState.gCost != bestMove.getOrDefault(currentKey, Integer.MAX_VALUE)) {
                continue;
            }
            h1Cost++;
            puzzle = currentState.puzzle; // Update current puzzle configuration

            // Exit loop if puzzle is solved
            if (isSolved(puzzle)) {
                goalState = currentState;
                break;
            }

            // Get position of zero to check valid moves
            zeroPos = findZeros(puzzle);
            row = zeroPos[0];
            col = zeroPos[1];

            if (row > 0) { // Add up if valid move
                nextMove = makeMove(puzzle, row, col, row-1, col);
                zeroPos = findZeros(nextMove);
                String childKey = puzzleKey(nextMove); // Create key for current state

                // Only add to queue if best move
                if (currentState.gCost + 1 < bestMove.getOrDefault(childKey, Integer.MAX_VALUE)) {
                    bestMove.put(childKey, currentState.gCost + 1);
                    // Get h1 or h2 value depending on user specification
                    if (functionType == 1) {
                        hVal = getNumMismatches(nextMove);
                    }
                    else if (functionType == 2) {
                        hVal = calculateDistance(nextMove);
                    }
                    // Create new puzzle state with updated information
                    Puzzle newPuzzle = new Puzzle(nextMove, zeroPos[0], zeroPos[1], currentState.gCost + 1, hVal, currentState);
                    puzzleQueue.add(newPuzzle);
                }
            }
            if (row < 2) { // Add down if valid move
                nextMove = makeMove(puzzle, row, col, row+1, col);
                zeroPos = findZeros(nextMove);
                String childKey = puzzleKey(nextMove);

                // Only add to queue if best move
                if (currentState.gCost + 1 < bestMove.getOrDefault(childKey, Integer.MAX_VALUE)) {
                    bestMove.put(childKey, currentState.gCost + 1);
                    // Get h1 or h2 value depending on user specification
                    if (functionType == 1) {
                        hVal = getNumMismatches(nextMove);
                    }
                    else if (functionType == 2) {
                        hVal = calculateDistance(nextMove);
                    }
                    // Create new puzzle state with updated information
                    Puzzle newPuzzle = new Puzzle(nextMove, zeroPos[0], zeroPos[1], currentState.gCost + 1, hVal, currentState);
                    puzzleQueue.add(newPuzzle);
                }
            }
            if (col < 2) { // Add right if valid move
                nextMove = makeMove(puzzle, row, col, row, col+1);
                zeroPos = findZeros(nextMove);
                String childKey = puzzleKey(nextMove);

                // Only add to queue if best move
                if (currentState.gCost + 1 < bestMove.getOrDefault(childKey, Integer.MAX_VALUE)) {
                    bestMove.put(childKey, currentState.gCost + 1);
                    // Get h1 or h2 value depending on user specification
                    if (functionType == 1) {
                        hVal = getNumMismatches(nextMove);
                    }
                    else if (functionType == 2) {
                        hVal = calculateDistance(nextMove);
                    }
                    // Create new puzzle state with updated information
                    Puzzle newPuzzle = new Puzzle(nextMove, zeroPos[0], zeroPos[1], currentState.gCost + 1, hVal, currentState);
                    puzzleQueue.add(newPuzzle);
                }
            }
            if (col > 0) { // Add left if valid move
                nextMove = makeMove(puzzle, row, col, row, col-1);
                zeroPos = findZeros(nextMove);
                String childKey = puzzleKey(nextMove);

                // Only add to queue if best move
                if (currentState.gCost + 1 < bestMove.getOrDefault(childKey, Integer.MAX_VALUE)) {
                    bestMove.put(childKey, currentState.gCost + 1);
                    // Get h1 or h2 value depending on user specification
                    if (functionType == 1) {
                        hVal = getNumMismatches(nextMove);
                    }
                    else if (functionType == 2) {
                        hVal = calculateDistance(nextMove);
                    }
                    // Create new puzzle state with updated information
                    Puzzle newPuzzle = new Puzzle(nextMove, zeroPos[0], zeroPos[1], currentState.gCost + 1, hVal, currentState);
                    puzzleQueue.add(newPuzzle);
                }
            }
        }

        if (goalState != null) {
            long endTime = System.nanoTime(); // Stop timer
            Stack<Puzzle> path = new Stack<>();
            Puzzle current = goalState;

            // Push path steps onto stack backwards (will be in order later)
            while (current != null) {
                path.push(current);
                current = current.parent;
            }

            while (!path.isEmpty()) {
                count++;
                // Pop first configuration off (equal to initial puzzle state, do not need to print twice)
                if (count == 1) {
                    path.pop();
                }
                System.out.println("Step " + count + ":");

                Puzzle puzzlePath = path.pop();
                h2Cost += puzzlePath.fCost;

                printPuzzle(puzzlePath.puzzle);
            }
                System.out.println("Search Cost h1: " + h1Cost);
                System.out.println("Search Cost h2: " + h2Cost);
            
            System.out.println("Time: " + ((endTime - startTime) / 1000000) + " ms");
        }
        else {
            System.out.println("No solution found.");
        }
    }

    /*
    * Solves 100 puzzle cases and prints information about them
    *  (Information includes: h1, h2, time, solution depth)
    */
    public static void multiTest(ArrayList<int[][]> testPuzzles) {
        System.out.println("Case #:\t\th(1):\th(2):\tTime (ms):\tSteps:");

        for (int i = 0; i < testPuzzles.size(); i++) {
            int row;
            int col;
            int h1Cost = 0;
            int h2Cost = 0;
            int count = 0;
            int[] zeroPos = new int[2];
            int[][] puzzle = testPuzzles.get(i);
            int[][] nextMove = new int[3][3];
            PriorityQueue<Puzzle> puzzleQueue = new PriorityQueue<>();
            Map<String, Integer> bestMove = new HashMap<>();

            zeroPos = findZeros(puzzle);

            // Initialize new Puzzle
            Puzzle initialState = new Puzzle(puzzle, zeroPos[0], zeroPos[1], 0, calculateDistance(puzzle), null);

            // If puzzle is able to be solved, add initial state to queue
            if (checkPuzzleValidity(puzzle) == true) {
                bestMove.put(puzzleKey(puzzle), 0);
                puzzleQueue.add(initialState);
            }

            Puzzle goalState = null;

            long startTime = System.nanoTime(); // Start timer

            // Loop will only be entered if puzzle is valid
            while (!puzzleQueue.isEmpty()) {
                Puzzle currentState = puzzleQueue.poll();
                String currentKey = puzzleKey(currentState.puzzle);

                if (currentState.gCost != bestMove.getOrDefault(currentKey, Integer.MAX_VALUE)) {
                    continue;
                }
                h1Cost++;
                puzzle = currentState.puzzle; // Update current puzzle configuration

                // If puzzle is solved, exit loop
                if (isSolved(puzzle)) {
                    goalState = currentState;
                    break;
                }

                // Get position of 0 to check valid moves
                zeroPos = findZeros(puzzle);
                row = zeroPos[0];
                col = zeroPos[1];


                if (row > 0) { // Add up if valid move
                    nextMove = makeMove(puzzle, row, col, row-1, col);
                    zeroPos = findZeros(nextMove);
                    String childKey = puzzleKey(nextMove);

                    // Only add to queue if best move
                    if (currentState.gCost + 1 < bestMove.getOrDefault(childKey, Integer.MAX_VALUE)) {
                        bestMove.put(childKey, currentState.gCost + 1);
                        // Create new puzzle state with updated information
                        Puzzle newPuzzle = new Puzzle(nextMove, zeroPos[0], zeroPos[1], currentState.gCost + 1, calculateDistance(nextMove), currentState);
                        puzzleQueue.add(newPuzzle);
                    }
                }
                if (row < 2) { // Add down if valid move
                    nextMove = makeMove(puzzle, row, col, row+1, col);
                    zeroPos = findZeros(nextMove);
                    String childKey = puzzleKey(nextMove);

                    // Only add to queue if best move
                    if (currentState.gCost + 1 < bestMove.getOrDefault(childKey, Integer.MAX_VALUE)) {
                        bestMove.put(childKey, currentState.gCost + 1);
                        // Create new puzzle state with updated information
                        Puzzle newPuzzle = new Puzzle(nextMove, zeroPos[0], zeroPos[1], currentState.gCost + 1, calculateDistance(nextMove), currentState);
                        puzzleQueue.add(newPuzzle);
                    }
                }
                if (col < 2) { // Add right if valid move
                    nextMove = makeMove(puzzle, row, col, row, col+1);
                    zeroPos = findZeros(nextMove);
                    String childKey = puzzleKey(nextMove);

                    // Only add to queue if best move
                    if (currentState.gCost + 1 < bestMove.getOrDefault(childKey, Integer.MAX_VALUE)) {
                        bestMove.put(childKey, currentState.gCost + 1);
                        // Create new puzzle state with updated information
                        Puzzle newPuzzle = new Puzzle(nextMove, zeroPos[0], zeroPos[1], currentState.gCost + 1, calculateDistance(nextMove), currentState);
                        puzzleQueue.add(newPuzzle);
                    }
                }
                if (col > 0) { // Add left if valid move
                    nextMove = makeMove(puzzle, row, col, row, col-1);
                    zeroPos = findZeros(nextMove);
                    String childKey = puzzleKey(nextMove);

                    // Only add to queue if best move
                    if (currentState.gCost + 1 < bestMove.getOrDefault(childKey, Integer.MAX_VALUE)) {
                        bestMove.put(childKey, currentState.gCost + 1);
                        // Create new puzzle state with updated information
                        Puzzle newPuzzle = new Puzzle(nextMove, zeroPos[0], zeroPos[1], currentState.gCost + 1, calculateDistance(nextMove), currentState);
                        puzzleQueue.add(newPuzzle);
                    }
                }

            }

            if (goalState != null) {
                long endTime = System.nanoTime(); // Stop timer
                Stack<Puzzle> path = new Stack<>();
                Puzzle current = goalState;
                
                // Push path steps onto stack backwards (will be in order later)
                while (current != null) {
                    path.push(current);
                    current = current.parent;
                }

                
                while (!path.isEmpty()) {
                    count++;

                    // Pop first configuration off (equal to initial puzzle state, do not need to print twice)
                    if (count == 1) {
                        path.pop();
                    }
                    Puzzle puzzlePath = path.pop();
                    h2Cost += calculateDistance(puzzlePath.puzzle);
                }
                System.out.println("Case " + (i + 1) + ":  \t " + h1Cost + "\t " + h2Cost + "\t  " + ((endTime - startTime) / 1000000) + " ms  \t " + count);
            }
            else {
                System.out.println("Case " + (i + 1) + ":  \t -- \t -- \t   -- ms\t --");
            }
        }
    }


    public static void main(String args[]){
        int testType;
        int puzzleType; // 1 if random puzzle, 2 if user-entered
        Scanner scan = new Scanner(System.in);
        boolean validAnswer = false;

        System.out.println("Select test type: \n[1] Single Test\n[2] 100 Case Test");
        testType = scan.nextInt();

        if (testType == 1 || testType == 2) {
            validAnswer = true;
        }
        while (validAnswer == false) {
            System.out.println("Invalid answer. Please enter 1 or 2.");
            testType = scan.nextInt();
            if (testType == 1 || testType == 2) {
                validAnswer = true;
            }
        }

        if (testType == 1) { // Call singleTest() if user chose single test
            singleTest();
        }
        else { // Otherwise generate 100 puzzles and call multi-test
            ArrayList<int[][]> testPuzzles = new ArrayList<>();
            for (int i = 0; i < 100; i++) {
                //Generate new random puzzles
                testPuzzles.add(i, genRandomPuzzle());
            }
            multiTest(testPuzzles);
        }
        
        scan.close();
    }
}