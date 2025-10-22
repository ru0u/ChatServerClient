import java.io.*;
import java.net.Socket;

public class ClientHandler implements Runnable{

    private Socket socket;
    private Server server;
    private DataInputStream in;
    private DataOutputStream out;
    private String name;

     public ClientHandler(Socket socket , Server server) {
        this.socket =socket;
        this.server =server;
         try {
            in = new DataInputStream(socket.getInputStream());
            out = new DataOutputStream(socket.getOutputStream());
        } catch (IOException e) {
            System.out.println("Error with input/output");
        }

    }

     public void run() {  // بداية run()
        try {
            // طلب اسم المستخدم
            out.writeUTF("What is your name?");
            name =in.readUTF().trim();

            while (name.isEmpty()) {
                out.writeUTF("Name cannot be empty! Please enter your name: ");
                name = in.readUTF().trim();
            }
               System.out.println(name + " joined the chat");
            server.broadcastMessage(name + " joined the chat", this);
            out.writeUTF("Hi " + name + ", you can start chatting or Type 'Bye' to exit");

             
            // استقبال الرسائل من العميل
            String message;
            while (true) {  // بداية حلقة while
                message = in.readUTF();

                if (message.equalsIgnoreCase("bye")) {
                     System.out.println(name + " left the chat");
                    server.broadcastMessage(name + " left the chat", this);
                    out.writeUTF("Bye Bye :)");
                    break;
                }

                // مؤقت: نطبع الرسائل على السيرفر فقط
                System.out.println(name + ": " + message);
                  server.broadcastMessage(name + ": " + message, this);
            } // نهاية while

              socket.close();
            server.removeClient(this);

        } catch (IOException e) {
            System.out.println("Connection lost with \" + name)");
        } 
    }   
        
         public void sendMessage(String msg) {
        try {
            out.writeUTF(msg);
        } catch (IOException e) {
            System.out.println("Error sending message to " + name);
        }
        } //end m
    } // نهاية run()

