import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class FileListMaker {
    private static final Scanner in = new Scanner(System.in);
    private static List<String> list = new ArrayList<>();
    private static boolean needsToBeSaved = false;
    private static String currentFileName = null;

    public static void main(String[] args) {
        boolean running = true;

        while (running) {
            displayMenu();
            String choice = getRegExString("Select an option", "[AaDdIiVvMmOoSsCcQq]").toUpperCase();

            try {
                switch (choice) {
                    case "A":
                        addItem();
                        break;
                    case "D":
                        deleteItem();
                        break;
                    case "I":
                        insertItem();
                        break;
                    case "V":
                        viewList();
                        break;
                    case "M":
                        moveItem();
                        break;
                    case "O":
                        openFile();
                        break;
                    case "S":
                        saveFile();
                        break;
                    case "C":
                        clearList();
                        break;
                    case "Q":
                        if (quitProgram()) {
                            running = false;
                        }
                        break;
                }
            } catch (IOException e) {
                System.out.println("File Error: " + e.getMessage());
            }
        }
        System.out.println("Goodbye!");
    }

    // --- Menu Actions ---

    private static void addItem() {
        String item = getNonZeroLenString("Enter the item to add");
        list.add(item);
        needsToBeSaved = true;
    }

    private static void deleteItem() {
        if (list.isEmpty()) {
            System.out.println("The list is empty. Nothing to delete.");
            return;
        }
        viewList();
        int index = getRangedInt("Enter the item number to delete", 1, list.size()) - 1;
        String removed = list.remove(index);
        System.out.println("Removed: " + removed);
        needsToBeSaved = true;
    }

    private static void insertItem() {
        int maxPos = list.size() + 1;
        int index = getRangedInt("Enter the position to insert at (1 to " + maxPos + ")", 1, maxPos) - 1;
        String item = getNonZeroLenString("Enter the item to insert");
        list.add(index, item);
        needsToBeSaved = true;
    }

    private static void viewList() {
        System.out.println("\n----------------------------------------");
        System.out.println("Current File: " + (currentFileName == null ? "[Unsaved New List]" : currentFileName));
        if (list.isEmpty()) {
            System.out.println("The list is currently empty.");
        } else {
            for (int i = 0; i < list.size(); i++) {
                System.out.printf("%d. %s%n", i + 1, list.get(i));
            }
        }
        System.out.println("----------------------------------------");
    }

    private static void moveItem() {
        if (list.size() < 2) {
            System.out.println("You need at least 2 items in the list to move an item.");
            return;
        }
        viewList();
        int fromIndex = getRangedInt("Enter the item number to move", 1, list.size()) - 1;
        int toIndex = getRangedInt("Enter the new position for this item", 1, list.size()) - 1;

        if (fromIndex != toIndex) {
            String itemToMove = list.remove(fromIndex);
            list.add(toIndex, itemToMove);
            needsToBeSaved = true;
            System.out.println("Moved \"" + itemToMove + "\" to position " + (toIndex + 1));
        } else {
            System.out.println("Item is already at that position.");
        }
    }

    private static void openFile() throws IOException {
        if (needsToBeSaved) {
            if (getYNConfirm("You have unsaved changes. Save current list before opening a new one?")) {
                saveFile();
            }
        }

        String fileName = getNonZeroLenString("Enter the filename to open (without .txt)");
        if (!fileName.endsWith(".txt")) {
            fileName += ".txt";
        }

        Path filePath = Paths.get(fileName);
        if (!Files.exists(filePath)) {
            System.out.println("File not found: " + fileName);
            return;
        }

        list = new ArrayList<>(Files.readAllLines(filePath));
        currentFileName = fileName;
        needsToBeSaved = false;
        System.out.println("Loaded " + fileName + " successfully.");
    }

    private static void saveFile() throws IOException {
        if (currentFileName == null) {
            String fileName = getNonZeroLenString("Enter a filename to save as (without .txt)");
            if (!fileName.endsWith(".txt")) {
                fileName += ".txt";
            }
            currentFileName = fileName;
        }

        Path filePath = Paths.get(currentFileName);
        Files.write(filePath, list);
        needsToBeSaved = false;
        System.out.println("List saved to " + currentFileName);
    }

    private static void clearList() {
        if (list.isEmpty()) {
            System.out.println("The list is already empty.");
            return;
        }
        if (getYNConfirm("Are you sure you want to clear all items from the list?")) {
            list.clear();
            needsToBeSaved = true;
            System.out.println("List cleared.");
        }
    }

    private static boolean quitProgram() throws IOException {
        if (needsToBeSaved) {
            if (getYNConfirm("You have unsaved changes. Would you like to save before quitting?")) {
                saveFile();
            } else if (!getYNConfirm("Are you sure you want to quit without saving?")) {
                return false; // Cancel quit
            }
        }
        return true;
    }

    // --- Helper Input Methods (SafeInput Equivalents) ---

    private static void displayMenu() {
        System.out.println("\nMenu Options:");
        System.out.println("A - Add an item       D - Delete an item    I - Insert an item");
        System.out.println("M - Move an item      V - View the list     C - Clear the list");
        System.out.println("O - Open a list file  S - Save the list     Q - Quit");
    }

    private static String getNonZeroLenString(String prompt) {
        String input;
        do {
            System.out.print(prompt + ": ");
            input = in.nextLine().trim();
        } while (input.isEmpty());
        return input;
    }

    private static int getRangedInt(String prompt, int low, int high) {
        int result = 0;
        boolean valid = false;
        do {
            System.out.print(prompt + " [" + low + "-" + high + "]: ");
            if (in.hasNextInt()) {
                result = in.nextInt();
                in.nextLine(); // Clear buffer
                if (result >= low && result <= high) {
                    valid = true;
                } else {
                    System.out.println("Error: Input out of range.");
                }
            } else {
                System.out.println("Error: Please enter a valid integer.");
                in.nextLine(); // Clear invalid input
            }
        } while (!valid);
        return result;
    }

    private static String getRegExString(String prompt, String regEx) {
        String input;
        do {
            System.out.print(prompt + ": ");
            input = in.nextLine().trim();
        } while (!input.matches(regEx));
        return input;
    }

    private static boolean getYNConfirm(String prompt) {
        String response = getRegExString(prompt + " [Y/N]", "[YyNn]");
        return response.equalsIgnoreCase("Y");
    }
}

