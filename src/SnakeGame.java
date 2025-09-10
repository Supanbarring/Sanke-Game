//Supandeep Singh Barring
// UCID: 30236828
// Purpose: Implement a simple snake game in Java.
import java.util.*;
public class SnakeGame {

    public static char[][] grid;

    public static int[][] snake;

    // The current length of the snake
    public static int snakeLength;

    // The game over flag
    public static boolean isGameOver = false;

    // Implement the following constants
    public static final int GRID_SIZE_X = 20; // the number of columns
    public static final int GRID_SIZE_Y = 10;// the number of rows
    public static final char SNAKE_CHAR = 'S';
    public static final char FOOD_CHAR = '@';
    public static final char EMPTY_CHAR = '.';
    public static final char WALL_CHAR = '#';
    public static final int MAX_SNAKE_LENGTH = 100;
    public static final char OBSTACLE_CHAR = '%'; // character for random obstacle
    public static final int NUM_OBSTACLES = 5; // number of obstacles

    // Gaps in walls (positions where walls are absent)
    public static final int[] TOP_GAPS = {4, 15};     // Columns with gaps on the top wall
    public static final int[] BOTTOM_GAPS = {4, 15};  // Columns with gaps on the bottom wall
    public static final int[] LEFT_GAPS = {3, 7};         // Rows with gaps on the left wall
    public static final int[] RIGHT_GAPS = {3, 7};        // Rows with gaps on the right wall


    public static int foodX;
    public static int foodY;
    /**
     * Initializes the grid, creates the wall, snake and food
     */
    public static void initializeGame() {
        grid = new char[GRID_SIZE_Y][GRID_SIZE_X];

        for (int i = 0; i < GRID_SIZE_Y; i++) {
            for (int j = 0; j < GRID_SIZE_X; j++) {
                if (i == 0 || i == GRID_SIZE_Y - 1 || j == 0 || j == GRID_SIZE_X - 1) {
                    grid[i][j] = WALL_CHAR;
                } else {
                    grid[i][j] = EMPTY_CHAR;
                }
            }
        }

        // gaps in walls
        // Top and bottom walls with gaps
        for (int j = 0; j < GRID_SIZE_X; j++) {
            if (isInArray(j, TOP_GAPS)) {
                grid[0][j] = EMPTY_CHAR; // Creates gap
            } else {
                grid[0][j] = WALL_CHAR;  // Ensure wall
            }

            if (isInArray(j, BOTTOM_GAPS)) {
                grid[GRID_SIZE_Y - 1][j] = EMPTY_CHAR; // Creates gap
            } else {
                grid[GRID_SIZE_Y - 1][j] = WALL_CHAR;  // Ensure wall
            }
        }

// Left and right walls with gaps
        for (int i = 0; i < GRID_SIZE_Y; i++) {
            if (isInArray(i, LEFT_GAPS)) {
                grid[i][0] = EMPTY_CHAR; // Creates gap
            } else {
                grid[i][0] = WALL_CHAR;  // Ensure wall
            }

            if (isInArray(i, RIGHT_GAPS)) {
                grid[i][GRID_SIZE_X - 1] = EMPTY_CHAR; // Creates gap
            } else {
                grid[i][GRID_SIZE_X - 1] = WALL_CHAR;  // Ensure wall
            }
        }


        generateObstacles();
        generateSnake();
        generateFood();
    }

    /**
     * Helper method to check if a value is in an array
     * From ChatGPT
     */
    public static boolean isInArray(int value, int[] array) {
        for (int v : array) {
            if (v == value) {
                return true;
            }
        }
        return false;
    }


    /**
     * Adds the snake to the game grid.
     */
    public static void generateSnake() {
        snakeLength = 3; // Starting with length 3
        snake = new int[MAX_SNAKE_LENGTH][2];

        boolean placed = false;

        while (!placed) {
            int headX, headY;
            // Randomly choose a head position within the grid, avoiding walls
            headX = (int)(Math.random() * (GRID_SIZE_Y - 2)) + 1; // 1 to GRID_SIZE_Y - 2
            headY = (int)(Math.random() * (GRID_SIZE_X - 2)) + 1; // 1 to GRID_SIZE_X - 2

            // Ensure head is not on obstacle or food
            if (grid[headX][headY] != EMPTY_CHAR) {
                continue;
            }

            // Randomly choose a direction
            int direction = (int) (Math.random() * 4); // 0 to 3

            // Check if the snake can be placed in the chosen direction
            boolean canPlace = true;
            for (int i = 0; i < snakeLength; i++) {
                int newX = headX;
                int newY = headY;

                switch (direction) {
                    case 0: // Up
                        newX = headX + i;
                        break;
                    case 1: // Down
                        newX = headX - i;
                        break;
                    case 2: // Left
                        newY = headY + i;
                        break;
                    case 3: // Right
                        newY = headY - i;
                        break;
                }

                // Check boundaries
                if (newX < 1 || newX >= GRID_SIZE_Y - 1 || newY < 1 || newY >= GRID_SIZE_X - 1) {
                    canPlace = false;
                    break;
                }

                // Check for overlapping segments
                for (int j = 0; j < i; j++) {
                    if (snake[j][0] == newX && snake[j][1] == newY) {
                        canPlace = false;
                        break;
                    }
                }

                if (!canPlace) {
                    break;
                }

                snake[i][0] = newX;
                snake[i][1] = newY;
            }

            if (canPlace) {
                placed = true;
            }
        }

        // Update the grid with the snake's initial position
        for (int i = 0; i < snakeLength; i++) {
            grid[snake[i][0]][snake[i][1]] = SNAKE_CHAR;
        }
    }

    /**
     * Updates the snake's position on the grid and adjusts the snake's body
     * coordinates. Note: coordinates are given in the order of (X, Y).
     *
     * @param newX The new X coordinate of the snake's head.
     * @param newY The new Y coordinate of the snake's head.
     */
    public static void updateSnakePosition(int newX, int newY) {

        // check if snake ate food
        boolean ateFood = (newX == foodX) && (newY == foodY);
        if (ateFood) {
            snakeLength++;
        }

        //Move snake
        for (int i = snakeLength - 1; i > 0; i--) {
            snake[i][0] = snake [i - 1][0];
            snake[i][1] = snake [i - 1][1];
        }

        //change head position
        snake[0][0] = newX;
        snake[0][1] = newY;

        //update and clear grid without clearing walls and obstacles
        for (int i =1; i < GRID_SIZE_Y - 1; i++) {
            for (int j = 1; j < GRID_SIZE_X - 1; j++) {
                if (grid[i][j] != FOOD_CHAR && grid[i][j] != OBSTACLE_CHAR) {
                    grid[i][j] = EMPTY_CHAR;
                }
            }
        }

        // Update the grid with the new snake position
        for (int i = 0; i < snakeLength; i++) {
            grid[snake[i][0]][snake[i][1]] = SNAKE_CHAR;
        }

        // If the snake ate food, generate new food
        if (ateFood) {
            generateFood();
        }
    }

    /**
     * Checks if the given coordinates are a valid move for the snake.
     * A move is valid if it is within the grid boundaries and does not
     * result in the snake colliding with itself or the walls.
     *
     * @param x The X coordinate to check.
     * @param y The Y coordinate to check.
     * @return true if the move is valid, false otherwise.
     */
    public static boolean isValidMove(int x, int y) {
        //Boundary check
        if (x < 0 || x >= GRID_SIZE_Y || y < 0 || y >= GRID_SIZE_X) {
            return false;
        }

        //wall and obstacle check
        if (grid[x][y] == WALL_CHAR || grid[x][y] == OBSTACLE_CHAR) {
            return false;
        }

        //Snake hitting itself check
        for (int i = 0; i < snakeLength; i++){
            if (snake[i][0] == x && snake[i][1] == y) {
                return false;
            }
        }

        return true;
    }

    /**
     * Displays the current state of the game grid to the console.
     * i.e., this is where you print the display to the console
     */
    public static void displayGrid() {
        for (int i = 0; i < GRID_SIZE_Y; i++) {
            for (int j = 0; j < GRID_SIZE_X; j++) {
                System.out.print(grid[i][j]);
            }
            System.out.println();
        }
    }

    /**
     * Generates random obstacles on the grid.
     */
    public static void generateObstacles() {
        int obstaclesPlaced = 0;
        while (obstaclesPlaced < NUM_OBSTACLES) {
            int obsX = (int) (Math.random() * (GRID_SIZE_Y - 2)) + 1;
            int obsY = (int) (Math.random() * (GRID_SIZE_X - 2)) + 1;

            // Ensure the obstacle is not placed on the snake or food or another obstacle
            if (grid[obsX][obsY] == EMPTY_CHAR) {
                grid[obsX][obsY] = OBSTACLE_CHAR;
                obstaclesPlaced++;
            }
        }
    }


    /**
     * Updates the snake's position based on the player's input direction.
     * If the move is valid, it updates the grid and checks for food.
     * Ends the game if the snake collides with the walls or itself.
     *
     * @param direction The direction in which to move the snake
     *                  ('w' for up, 's' for down, 'a' for left, 'd' for right).
     */
    public static void moveSnake(char direction) {
        int headX = snake [0][0];
        int headY = snake [0][1];
        int newX = headX, newY = headY;   // new head position on direction
        // check if the move is valid, if not, the game ends
        switch (direction) {
            case 'w': newX = headX - 1; break;   //up
            case 's': newX = headX + 1; break;   //down
            case 'a': newY = headY- 1; break;    //left
            case 'd': newY = headY + 1; break;   //right
            case 'q': isGameOver = true; break;  //quit
            default:                             // doesn't stop game if input is invalid
                System.out.println("Invalid direction! Use 'w', 'a', 's', or 'd'.");
                return;
        }

        // Handle wrap-around movement through gaps
        // Check if new position is a wall
        // Wrap Around Logic from ChatGPT
        if (newX == 0) { // Top wall
            if (isInArray(headY, TOP_GAPS)) {
                newX = GRID_SIZE_Y - 2; // Wrap to bottom (just inside the wall)
            } else {
                isGameOver = true;
                System.out.println("Game Over! You hit a wall.");
                return;
            }
        } else if (newX == GRID_SIZE_Y - 1) { // Bottom wall
            if (isInArray(headY, BOTTOM_GAPS)) {
                newX = 1; // Wrap to top (just inside the wall)
            } else {
                isGameOver = true;
                System.out.println("Game Over! You hit a wall.");
                return;
            }
        }

        if (newY == 0) { // Left wall
            if (isInArray(headX, LEFT_GAPS)) {
                newY = GRID_SIZE_X - 2; // Wrap to right (just inside the wall)
            } else {
                isGameOver = true;
                System.out.println("Game Over! You hit a wall.");
                return;
            }
        } else if (newY == GRID_SIZE_X - 1) { // Right wall
            if (isInArray(headX, RIGHT_GAPS)) {
                newY = 1; // Wrap to left (just inside the wall)
            } else {
                isGameOver = true;
                System.out.println("Game Over! You hit a wall.");
                return;
            }
        }

        // move validation
        if (!isValidMove(newX, newY)){
            isGameOver = true;
            System.out.println("Game Over!");
            return;
        }

        updateSnakePosition(newX, newY);
    }


    /**
     * Generates a food item at a random empty position on the grid.
     */
    public static void generateFood() {
        do {
            foodX = (int)(Math.random() * (GRID_SIZE_Y - 2)) + 1;
            foodY = (int)(Math.random() * (GRID_SIZE_X - 2)) + 1;

            // Ensure the food is not placed on the snake
            boolean onSnake = false;
            for (int i = 0; i < snakeLength; i++) {
                if (snake[i][0] == foodX && snake[i][1] == foodY) {
                    onSnake = true;
                    break;
                }
            }

            // check if food generated on snake body
            if (!onSnake) {
                grid[foodX][foodY] = FOOD_CHAR;
                break;
            }
        } while (grid[foodX][foodY] != EMPTY_CHAR);
    }

    public static void main(String[] args) {
        initializeGame();
        displayGrid();

        Scanner scanner = new Scanner(System.in);

        // game loop
        while (!isGameOver) {
            System.out.println("Enter: w/a/s/d/q: ");
            String input = scanner. nextLine();

            //Handles error when Player inputs Empty string
            if (input.isEmpty()) {
                System.out.println("No input detected. Please enter a direction.");
                continue;
            }

            char direction = input.charAt(0);
            moveSnake(direction);
            displayGrid();
        }
        scanner.close();
    }
}