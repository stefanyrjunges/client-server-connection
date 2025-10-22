import java.io.*;
import java.net.*;

public class ImportLoansManager {

    private final PrintWriter out;
    private final BufferedReader in;

    public ImportLoansManager(PrintWriter out, BufferedReader in) {
        this.out = out;
        this.in = in;
    }

    public void importLoans(String urlString) {
        int imported = 0;
        int skipped = 0;

        System.out.println("Downloading file from: " + urlString);

        try {
            URL url = new URL(urlString);
            //Opening connection to the resource to send get request
            URLConnection urlConn = url.openConnection();

            //Establishing safety time limits for the request
            urlConn.setConnectTimeout(10000);
            urlConn.setReadTimeout(10000);

            try (BufferedReader br = new BufferedReader(new InputStreamReader(urlConn.getInputStream()))) {

                //Reading first line of the file to check if it's null/if it contains borrower's name
                String firstLine = br.readLine();
                if (firstLine == null || !firstLine.trim().toLowerCase().startsWith("borrower=")) {
                    System.out.println("Structure error: must start with 'borrower=<name>'");
                    return;
                }

                //Extracting borrower's name
                String borrower = firstLine.substring("borrower=".length()).trim();
                System.out.println("Borrower: " + borrower);

                String line;
                //Starting from line 2 because first line was already checked
                int lineNumber = 2;

                //Looping through the lines in the file
                while ((line = br.readLine()) != null) {

                    //Removing blank spaces
                    line = line.trim();

                    //Checking if current line is empty and ignoring
                    if (line.isEmpty()) continue;

                    //Splitting the input into two
                    String[] importParts = line.split(";", 2);

                    //Checking if structure is correct
                    if (importParts.length < 2) {
                        System.out.println("Skipped line " + lineNumber + ": missing ';'");
                        skipped++;
                        lineNumber++;
                        continue;
                    }

                    //Extracting date and title
                    String date = importParts[0].trim();
                    String title = importParts[1].trim();

                    //Checking if date and time are in the file
                    if (date.isEmpty() || title.isEmpty()) {
                        System.out.println("Skipped line " + lineNumber + ": empty date or title");
                        skipped++;
                        lineNumber++;
                        continue;
                    }

                    //Sending the action from the borrower to the server after extracting from file
                    String command = "borrow; " + borrower + "; " + date + "; " + title;
                    out.println(command);

                    //Displaying server response
                    String response = in.readLine();
                    if (response != null) {
                        System.out.println("Response: " + response);
                        imported++;
                    } else {
                        System.out.println("No server response for line: " + lineNumber);
                        skipped++;
                    }

                    lineNumber++;
                }

            }

            System.out.println("\nFinished import.");
            System.out.println("Imported: " + imported + "; Skipped: " + skipped);

        } catch (MalformedURLException e) {
            System.out.println("Invalid URL: " + e.getMessage());
        } catch (FileNotFoundException e) {
            System.out.println("File not found.");
        } catch (IOException e) {
            System.out.println("HTTP GET failed: " + e.getMessage());
        }
    }
}