/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package assignment2;


import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.SocketException;
import javafx.application.Platform;

/**
 *
 * @author Alyss
 */
public final class ClientThread implements Runnable {

    /* The socket of the client */
	private Socket clientSocket;
	/* Server class from which thread was called */
	private Server baseServer;
	private BufferedReader incomingMessageReader;
	private PrintWriter outgoingMessageWriter;
	/* The name of the client */
	private String clientName;
        
        public Socket getClientSocket() {
        return clientSocket;
    }

    public String getClientName() {
        return clientName;
    }

    public void setClientSocket(Socket clientSocket) {
        this.clientSocket = clientSocket;
    }
    
    
    
      public void writeToServer(String input)
    {
        outgoingMessageWriter.println(input);
    }
    
    public String getClientNameFromNetwork() throws IOException
    {
        //getting the name of the client whichis the first data transaction 
        //in the server client 
        
        return incomingMessageReader.readLine();
    }
	public ClientThread(Socket clientSocket, Server baseServer) {
		this.setClientSocket(clientSocket);
		this.baseServer = baseServer;
		try {
/*
* Reader to get all incoming messages that the client passes to the
* server
*/
incomingMessageReader = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
/* Writer to write outgoing messages from the server to the client */
outgoingMessageWriter = new PrintWriter(clientSocket.getOutputStream(), true);
                }
                catch(IOException e){
                }
        }
    
    @Override
    public void run() {

try {
this.clientName = getClientNameFromNetwork();
Platform.runLater(new Runnable() {
@Override
    public void run() {
    baseServer.clientNames.add(clientName + " - "+ clientSocket.getRemoteSocketAddress());
    }
});
String inputToServer;
while (true) {
    inputToServer = incomingMessageReader.readLine();
    baseServer.writeToAllSockets(inputToServer);
}
} catch (SocketException e) {
    baseServer.clientDisconnected(this);
} catch (IOException e) {
}
	}//end of run method
    
  

    
    
    
    
}//end of class

