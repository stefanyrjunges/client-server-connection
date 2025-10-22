import java.io.*;
import java.net.Socket;
import java.util.*;

public class ClientInputManager implements Runnable {

    private final Socket socket;
    private final Map<String, List<String>> loans;
    private BufferedReader in;
    private PrintWriter out;

    public ClientInputManager(Socket socket, Map<String, List<String>> loans) {
        this.socket = socket;
        this.loans = loans;
    }

    @Override
    public void run() {
        try {
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            String input;
            //Server reads client message until connection ends
            while ((input = in.readLine()) != null) {
                //If client sent "STOP", then terminate the connection
                if (input.equalsIgnoreCase("STOP")) {
                    out.println("TERMINATE");
                    break;
                }

                try {
                    //Calling method to handle action chosen by the user
                    handleAction(input);
                } catch (InvalidCommandException e) {
                    out.println("InvalidCommandException: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.out.println("Client disconnected: " + e.getMessage());
        } finally {
            closeResources();
        }
    }

    private void handleAction(String input) throws InvalidCommandException {
        //Taking the input and splitting it into parts
        String[] structureParts = input.split(";");

        //Checking if the structure is correct
        if (structureParts.length < 4) {
            throw new InvalidCommandException("Structure must have 4 fields (action; borrower; date; title)");
        }

        //Extracting parts of the input
        String action = structureParts[0].trim().toLowerCase();
        String borrower = structureParts[1].trim();
        String title = structureParts[3].trim();
        String date = structureParts[2].trim();

        //Switching between different actions and calling the corresponding methods
        switch (action) {
            case "borrow":
                borrowBook(borrower, title, date);
                break;
            case "return":
                returnBook(borrower, title);
                break;
            case "list":
                listBooks(borrower);
                break;
            default:
                throw new InvalidCommandException("Action '" + action + "' is not supported. Valid actions: borrow, return, list, import");
        }
    }

    private void borrowBook(String borrower, String title, String date) {
        List<String> books;
        //Allowing only one thread at a time
        synchronized (loans) {
            //Checking if any client has already borrowed the book by looping through the HashMap
            for (Map.Entry<String, List<String>> entry : loans.entrySet()) {
                for (String borrowedTitle : entry.getValue()) {
                    //Ensuring titles are case-insensitive
                    if (borrowedTitle.equalsIgnoreCase(title)) {
                        //Checking if the client holding the book is the client trying to borrow it
                        if (borrower.equalsIgnoreCase(entry.getKey())){
                            out.println("You already hold the book \"" + title + "\"!");
                        } else {
                            out.println("Sorry, the book \"" + title + "\" has already been borrowed by " + entry.getKey());
                        }
                        return;
                    }
                }
            }

            //Getting an existing borrower or creating a new one
            books = loans.getOrDefault(borrower, new ArrayList<>());

            //Adding the title to the list of books
            books.add(title);

            //Sorting the list to make it consistent
            Collections.sort(books);
            loans.put(borrower, books);
        }

        out.println("Book borrowed successfully: \"" + title + "\"; Date: " + date + "; List of books held by client: " + books);
    }

    private void returnBook(String borrower, String title) throws InvalidCommandException {
        List<String> books;

        //Allowing only one thread at a time
        synchronized (loans) {
            //Using the key (name) to find the associated value (book)
            books = loans.get(borrower);

            //Looping through books to check if borrower has loaned the book and making it case-insensitive
            boolean found = false;
            for (String b : books) {
                if (b.equalsIgnoreCase(title)) {
                    found = true;
                    //Removing book from the list
                    books.remove(b);
                    //Sorting the list to make it consistent
                    Collections.sort(books);
                    break;
                }
            }

            //Displaying error if book hasn't been found
            if (!found) {
                throw new InvalidCommandException("Sorry, the following book is unable to be returned because " + borrower + " does not hold \"" + title + "\"");
            }
        }

        out.println("Book returned successfully: \"" + title + "\"; List of books held by client: " + books);
    }


    private void listBooks(String borrower) {
        //Allowing only one thread at a time
        synchronized (loans) {
            //Using the key (name) to find the associated value (book)
            List<String> books = loans.get(borrower);

            //Checking if borrower is holding any book
            if (books == null || books.isEmpty()) {
                out.println("[No books on loan]");
            } else {
                //Sorting the list to make it consistent
                Collections.sort(books);
                out.println("Books borrowed by " + borrower + ": " + books);
            }
        }
    }

    //Method to close the resources
    private void closeResources() {
        try {
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null) socket.close();
        } catch (IOException e) {
            System.out.println("Error closing connection - " + e.getMessage());
        }
        System.out.println("Client connection closed.");
    }
}