package ServerManagers;

import network.Request;
import network.Response;

import java.io.*;
import java.net.Socket;

public class ServerRouter {

    private final Socket socket;

    public ServerRouter(Socket socket) {
        this.socket = socket;
    }

    public Request receive() throws IOException, ClassNotFoundException {
        DataInputStream dis = new DataInputStream(socket.getInputStream());


        int requestSize = dis.readInt();

        byte[] requestBytes = new byte[requestSize];
        dis.readFully(requestBytes);

        ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(requestBytes));
        return (Request) ois.readObject();
    }
    public void send(Response response) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ObjectOutputStream oos = new ObjectOutputStream(baos);
        oos.writeObject(response);
        oos.flush();
        DataOutputStream dos = new DataOutputStream(socket.getOutputStream());

        byte[] responseBytes = baos.toByteArray();
        dos.writeInt(responseBytes.length);
        dos.write(responseBytes);
        dos.flush();
    }
}
