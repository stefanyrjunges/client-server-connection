import java.io.*;
import java.net.*;
import java.util.Scanner;

public class LibraryClient {
    private final String host;
    private final int port;

    public LibraryClient(String host, int port) {
        this.host = host;
        this.port = port;
    }

    public static void main(String[] args) {
        //Setting a default host
        String host = "localhost";
        //Setting a default port
        int port = 5000;
        //Starting the client side
        new LibraryClient(host, port).start();
    }

    public void start() {
        System.out.println("Connecting to server " + host + ":" + port + "...");
        try (Socket socket = new Socket(host, port);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             Scanner sc = new Scanner(System.in)) {

            //Calling a helper class to handle imports
            ImportLoansManager importLoansMng = new ImportLoansManager(out, in);

            System.out.println("""
                    Successfully connected to the server!
                    ⚠︎ Please send your message in the following format:
                    #####For borrow OR return:
                    ➜➜➜ action; borrower name; date; book title
                    #####For list:
                    ➜➜➜ action; borrower name; -; -
                    ⚠ You can also import loans by using: import; https://tinyurl.com/yf3xnu4z
                    ⚠ Type STOP to end connection anytime!
                    """);

            while (true) {
                //Storing user input
                String userInput = sc.nextLine().trim();

                //If the user sent "import"
                if (userInput.toLowerCase().startsWith("import;")) {
                    //Splitting the input into two
                    String[] importParts = userInput.split(";", 2);

                    //Checking if structure is correct
                    if (importParts.length < 2) {
                        System.out.println("Structure error. Please use: import; <public URL>");
                        continue;
                    }

                    //Extracting the URL from the input array
                    String url = importParts[1].trim();

                    //Calling helper method to analyse the file
                    importLoansMng.importLoans(url);
                    continue;
                }

                out.println(userInput);

                //Storing and printing response from server
                String response = in.readLine();
                System.out.println(response);

                //Break the loop in case user wants to stop connection
                if (userInput.equalsIgnoreCase("STOP")) {
                    break;
                }
            }

        } catch (IOException e) {
            System.out.println("Client error - " + e.getMessage());
        }
    }
}