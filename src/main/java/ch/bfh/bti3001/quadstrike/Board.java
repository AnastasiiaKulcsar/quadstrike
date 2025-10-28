package ch.bfh.bti3001.quadstrike;

import java.awt.Point;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Represents the game board for the QuadStrike game.
 */
public class Board {

    private final Map<Point, Cell> gameBoard = new HashMap<>();
    private int minX = 0, maxX = 0, minY = 0, maxY = 0;
    private List<Point> winningCells = new ArrayList<>();

    /**
     * Initializes the game board with a single empty cell at (0, 0).
     */
    public Board() {
        resetBoard();
    }

    public int getMinX() {
        return minX;
    }

    public int getMaxX() {
        return maxX;
    }

    public int getMinY() {
        return minY;
    }

    public int getMaxY() {
        return maxY;
    }

    public int getWidth() {
        return maxX - minX + 1;
    }

    public int getHeight() {
        return maxY - minY + 1;
    }

    /**
     * Determines if a cell is empty.
     */
    public boolean isEmpty(int x, int y) {
        return gameBoard.getOrDefault(new Point(x, y), Cell.UNPLAYABLE) == Cell.EMPTY;
    }

    /**
     * Determines if a cell is marked (either CROSS or CIRCLE).
     */
    public boolean isMarked(int x, int y) {
        Cell cell = gameBoard.getOrDefault(new Point(x, y), Cell.EMPTY);
        return cell == Cell.CROSS || cell == Cell.CIRCLE;
    }

    /**
     * Determines if a cell is marked with a cross.
     */
    public boolean isCrossed(int x, int y) {
        return gameBoard.getOrDefault(new Point(x, y), Cell.EMPTY) == Cell.CROSS;
    }

    /**
     * Determines if a cell is marked with a circle.
     */
    public boolean isCircled(int x, int y) {
        return gameBoard.getOrDefault(new Point(x, y), Cell.EMPTY) == Cell.CIRCLE;
    }

    /**
     * Determines if a cell is outside the board boundaries.
     */
    public boolean isOutside(int x, int y) {
        return x < minX || x > maxX || y < minY || y > maxY;
    }

    /**
     * Determines if a cell is playable based on the game rules.
     */
    public boolean isPlayable(int x, int y) {
    	
        // If the game is over, no cells are playable
        if (!winningCells.isEmpty()) {
            return false;
        }
        
        // Special case for the very first move
        if (x == 0 && y == 0 && isEmpty(0, 0) && gameBoard.size() == 1) {
            return true;
        }

        if (isOutside(x, y) || isMarked(x, y)) {
            return false;
        }

        Point[] neighbors = {
            new Point(x + 1, y), new Point(x - 1, y),
            new Point(x, y + 1), new Point(x, y - 1),
            new Point(x + 1, y + 1), new Point(x - 1, y - 1),
            new Point(x + 1, y - 1), new Point(x - 1, y + 1)
        };
        for (Point neighbor : neighbors) {
            if (isMarked(neighbor.x, neighbor.y)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Marks a cell with a cross.
     */
    public void playCross(int x, int y) {
        play(x, y, Cell.CROSS);
    }

    /**
     * Marks a cell with a circle.
     */
    public void playCircle(int x, int y) {
        play(x, y, Cell.CIRCLE);
    }

    /**
     * Clears the board and resets to the initial state.
     */
    public void clear() {
        resetBoard();
    }

    /**
     * Checks if the game is over.
     */
    public boolean gameOver() {
        winningCells.clear(); // Clear previous winning cells
        for (Point point : gameBoard.keySet()) {
            Cell cell = gameBoard.get(point);
            if (cell == Cell.CROSS || cell == Cell.CIRCLE) {
                if (checkWinningCondition(point, 1, 0, cell, winningCells) || // Horizontal
                    checkWinningCondition(point, 0, 1, cell, winningCells) || // Vertical
                    checkWinningCondition(point, 1, 1, cell, winningCells) || // Diagonal (\)
                    checkWinningCondition(point, 1, -1, cell, winningCells)) { // Diagonal (/)
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Resets the board to its initial state.
     */
    private void resetBoard() {
        gameBoard.clear();
        gameBoard.put(new Point(0, 0), Cell.EMPTY);
        minX = maxX = minY = maxY = 0;
    }

    /**
     * Expands the board boundaries and updates cell states after a move.
     */
    private void play(int x, int y, Cell cell) {
        if (!isPlayable(x, y)) {
            throw new RuntimeException("The cell at (" + x + ", " + y + ") is not playable.");
        }

        Point point = new Point(x, y);
        gameBoard.put(point, cell);

        // Update board boundaries
        minX = Math.min(minX, x - 1);
        maxX = Math.max(maxX, x + 1);
        minY = Math.min(minY, y - 1);
        maxY = Math.max(maxY, y + 1);

        // Add empty cells in the surrounding area
        for (int i = x - 1; i <= x + 1; i++) {
            for (int j = y - 1; j <= y + 1; j++) {
                Point neighbor = new Point(i, j);
                if (!gameBoard.containsKey(neighbor)) {
                    gameBoard.put(neighbor, Cell.EMPTY);
                }
            }
        }
    }
    /**
     * Returns the coordinates of the winning cells if there is a winning condition.
     * Otherwise, returns an empty list.
     */
    @SuppressWarnings("exports")
	public List<Point> getWinningCells() {
        List<Point> winningCells = new ArrayList<>();
        for (Point point : gameBoard.keySet()) {
            Cell cell = gameBoard.get(point);
            if (cell == Cell.CROSS || cell == Cell.CIRCLE) {
                if (checkWinningCondition(point, 1, 0, cell, winningCells) || // Horizontal
                    checkWinningCondition(point, 0, 1, cell, winningCells) || // Vertical
                    checkWinningCondition(point, 1, 1, cell, winningCells) || // Diagonal (\)
                    checkWinningCondition(point, 1, -1, cell, winningCells)) { // Diagonal (/)
                    return winningCells;
                }
            }
        }
        return new ArrayList<>(); // No winning condition found
    }

    /**
     * Checks for a winning condition in a specific direction and collects the winning cells.
     */
    private boolean checkWinningCondition(Point start, int dx, int dy, Cell cell, List<Point> winningCells) {
        List<Point> tempWinningCells = new ArrayList<>();
        tempWinningCells.add(start);
        for (int i = 1; i < 4; i++) {
            Point next = new Point(start.x + i * dx, start.y + i * dy);
            if (cell.equals(gameBoard.get(next))) {
                tempWinningCells.add(next);
            } else {
                break;
            }
        }
        for (int i = 1; i < 4; i++) {
            Point prev = new Point(start.x - i * dx, start.y - i * dy);
            if (cell.equals(gameBoard.get(prev))) {
                tempWinningCells.add(prev);
            } else {
                break;
            }
        }
        if (tempWinningCells.size() >= 4) {
            winningCells.addAll(tempWinningCells);
            return true;
        }
        return false;
    }   
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("+").append("–––+".repeat(getWidth())).append("\n");

        for (int y = maxY; y >= minY; y--) {
            for (int x = minX; x <= maxX; x++) {
                Point point = new Point(x, y);
                Cell cell = gameBoard.getOrDefault(point, Cell.UNPLAYABLE);
                if (winningCells.contains(point)) {
                    sb.append("| # ");
                } else if (cell == Cell.CROSS) {
                    sb.append("| X ");
                } else if (cell == Cell.CIRCLE) {
                    sb.append("| O ");
                } else {
                    sb.append("|   ");
                }
            }
            sb.append("| ").append(y).append("\n");
            sb.append("+").append("–––+".repeat(getWidth())).append("\n");
        }
        for (int x = minX; x <= maxX; x++) {
            sb.append(String.format("%3d ", x));
        }
        return sb.toString();
    }

}
