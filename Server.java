import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class Server {
int portNumber=1024;
    public Server(int portNUmber) throws IOException {
        this.portNumber = portNUmber;
    }

    public void startServer() throws IOException {
         try(ServerSocket serverSocket = new ServerSocket(portNumber)) {
            System.out.println("Establishing connection. please wait...." );
            while (!serverSocket.isClosed()) {
                Socket socket = serverSocket.accept();
                System.out.println("Connected");// not sure if this is correct
                ClientApp client = new ClientApp(socket);
                thread thread = new Thread(ClientApp);
                client.start(); //join?
            }
        }

    }catch (IOException e) {
           System.out.println(e);
    }
    
    Public void closeServer() throws IOException {
        try{
            if(serverSocket != null ){
                serverSocket.close();
            }}
        catch(IOException e){
            System.out.println(e);
        }
        // Broadcasts a message to all connected clients EXCEPT the sender

    
    public static void main(String[] args) throws IOException {
        Server server = new Server(1024);

        server.startServer();
    }
}}