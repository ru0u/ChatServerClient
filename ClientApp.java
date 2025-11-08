import java.io.*;
import java.net.*;
import java.util.Scanner;

public class ClientApp{

    private static final String SERVER_IP = "172.20.10.3"; 
    private static final int SERVER_PORT = 1254;

    private Socket socket; 
    private DataInputStream dataIn; // Stream to read (receiving)
    private DataOutputStream dataOut; // Stream to write (sending) 

    public void startClient() {

        Scanner scanner = new Scanner(System.in); 

        try {

            socket = new Socket(SERVER_IP, SERVER_PORT);  // Establish connection

            System.out.println("Connection established to " + SERVER_IP + ":" + SERVER_PORT); 

            // (I/O streams)
            dataOut = new DataOutputStream(socket.getOutputStream()); 
            dataIn = new DataInputStream(socket.getInputStream());   



            // thread for receiving messages 
            Thread readerThread = new Thread(new ClientReader());
            readerThread.start();

            // Handle sending messages from user
            new ClientWriter(scanner).run();

        } catch (IOException e) {

            System.err.println("Connection error: Is the server running? " + e.getMessage());

        } finally {
            //close resources when done
            closeResources();
            scanner.close();
        }
    }

    // Handles incoming messages from the server
    private class ClientReader implements Runnable {

        public void run() {
            try {
                while (socket.isConnected()) {

                    String message = dataIn.readUTF(); // Receive message from server
                    System.out.println(message);      

                }

            } catch (IOException e) {
            } finally {
                closeResources();
                System.out.println("Good bye."); 
            }
        } // ends when connection is closed
    }

     // Handles sending user messages to the server
    private class ClientWriter implements Runnable {
        private Scanner scanner;

        public ClientWriter(Scanner scanner) {
            this.scanner = scanner;   // Reuse the same scanner
        }

        public void run() {
            try {

                while (socket.isConnected()) { // Keep sending messages while connected
                    String line = scanner.nextLine(); 

                    // If user types "bye" >>> close connection
                    if (line.trim().equalsIgnoreCase("bye")) {
                        dataOut.writeUTF("bye"); 
                        break; 
                    }

                    dataOut.writeUTF(line);   // Otherwise send message to server
                }

            } catch (IOException e) {
            } finally {
                closeResources();
            }
        }
    }

    // Closes all resources (streams and socket)
    private void closeResources() {
        try {
            if (dataOut != null) dataOut.close();
            if (dataIn != null) dataIn.close();
            if (socket != null && !socket.isClosed()) socket.close(); 
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    
    public static void main(String[] args) {
        new ClientApp().startClient();  // starts the client application
    }
}
