import java.io.*;
import java.net.*;
import java.util.Scanner;

public class ClientApp{

    //???
    private static final String SERVER_IP = "172.20.10.3"; 
    private static final int SERVER_PORT = 1254;

    private Socket socket; // TCP connection endpoint
    private DataInputStream dataIn; // Stream to read (receiving)
    private DataOutputStream dataOut; // Stream to write (sending) 

    public void startClient() {

        Scanner scanner = new Scanner(System.in); // Scanner used to read input 

        try {

            socket = new Socket(SERVER_IP, SERVER_PORT);  // Establish the TCP connection

            System.out.println("Connection established to " + SERVER_IP + ":" + SERVER_PORT);  // Inform the user that the connection is established

            // Set up (I/O streams)
            dataOut = new DataOutputStream(socket.getOutputStream()); 
            dataIn = new DataInputStream(socket.getInputStream());   

           /*  System.out.print("What is your name? ");
            String userName = scanner.nextLine();
            dataOut.writeUTF(userName); // Send name as the first message */

            // (Receiver Thread (ClientReader) Start a background thread to receive messages from the serve ,This is crucial to prevent the application from blocking
            Thread readerThread = new Thread(new ClientReader());
            readerThread.start();

            // Handle sending messages from user (on main thread)
            new ClientWriter(scanner).run();

        } catch (IOException e) {

            System.err.println("Connection error: Is the server running? " + e.getMessage());

        } finally {
            // Always close resources when done
            closeResources();
            scanner.close();
        }
    }

    private class ClientReader implements Runnable {

        public void run() {
            try {
                while (socket.isConnected()) {

                    String message = dataIn.readUTF(); // Receive message from server
                    System.out.println(message);       // Print it to the user

                }

            } catch (IOException e) {
            } finally {
                closeResources();
                System.out.println("Good bye."); 
            }
        }
    }

    // ClientWriter: threed
    //It runs on the main thread, while ClientReader runs in the background
    private class ClientWriter implements Runnable {
        private Scanner scanner;

        public ClientWriter(Scanner scanner) {
            this.scanner = scanner;   // // Reuse the same scanner from main method
        }

        public void run() {
            try {

                while (socket.isConnected()) { // Keep sending messages while connected
                    String line = scanner.nextLine(); // Read user input

                    // If user types "bye", tell server and close connection
                    if (line.trim().equalsIgnoreCase("bye")) {
                        dataOut.writeUTF("bye"); 
                        break; 
                    }

                    dataOut.writeUTF(line);   // Otherwise, send message to server
                }

            } catch (IOException e) {
            } finally {
                closeResources();
            }
        }
    }

    // Closes all resources safely: output stream, input stream, and socket.
    private void closeResources() {
        try {
            if (dataOut != null) dataOut.close();
            if (dataIn != null) dataIn.close();
            if (socket != null && !socket.isClosed()) socket.close(); 
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // main method to start the client application
    public static void main(String[] args) {
        new ClientApp().startClient();  // starts the client application
    }
}
