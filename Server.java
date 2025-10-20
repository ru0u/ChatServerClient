import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class Server {
   private final int portNumber;
    private ServerSocket serverSocket;
    // List to hold all active client handlers for broadcasting messages
    private final List<ClientHandler> clientHandlers = new ArrayList<>();
    
    public Server(int portNUmber)  {
        this.portNumber = portNUmber;
    }

    public void startServer() {
         try {
            serverSocket = new ServerSocket(portNumber);
            System.out.println("Establishing connection. please wait...." );

            while (!serverSocket.isClosed()) {
                Socket socket = serverSocket.accept();
                System.out.println("Connected");
                
                // Add the new client handler to the list
                ClientHandler clientHandler = new ClientHandler(socket, this);
                clientHandlers.add(clientHandler);

                Thread thread = new Thread(clientHandler);
                thread.start(); //join?
            }
        }

    catch (IOException e) {
           System.out.println(e);
    }
    }  
    // Broadcasts a message to all connected clients EXCEPT the sender 
    public void broadcastMessage(String message, ClientHandler sender) {
        for (ClientHandler clientHandler : clientHandlers) {
            // Don't send the message to the sender or same sender
            if (clientHandler != sender) { //sender == null || clientHandler != sender??
                clientHandler.sendMessage(message);
            }
        }
    }
    //remove a client who has left
    public void removeClient(ClientHandler clientHandler) {
        clientHandlers.remove(clientHandler);
    }

    public void closeServer() throws IOException {
        try{
            if(serverSocket != null && !serverSocket.isClosed() )
                serverSocket.close();
            }
        catch(IOException e){
            System.out.println(e);
        }
    }

    
    public static void main(String[] args) throws IOException {
        Server server = new Server(1024);

        server.startServer();
    }
}