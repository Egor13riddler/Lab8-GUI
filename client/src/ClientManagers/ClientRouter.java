package ClientManagers;

import network.Request;
import network.Response;

import java.io.*;
import java.nio.ByteBuffer;
import java.nio.channels.SocketChannel;

public class ClientRouter {

    private final SocketChannel channel;

    public ClientRouter(SocketChannel channel) {
        this.channel = channel;
    }

    public Response sendAndReceive(Request request) throws IOException, ClassNotFoundException {
        send(request);
        return receive();
    }

    public void send(Request request) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ObjectOutputStream oos = new ObjectOutputStream(baos);
        oos.writeObject(request);
        oos.flush();

        byte[] requestBytes = baos.toByteArray();

        ByteBuffer buffer = ByteBuffer.allocate(4 + requestBytes.length);
        buffer.putInt(requestBytes.length);
        buffer.put(requestBytes);
        buffer.flip();

        while (buffer.hasRemaining()) {
            channel.write(buffer);
        }

        //channel.write(ByteBuffer.wrap(baos.toByteArray()));
    }

    public Response receive() throws IOException, ClassNotFoundException {

        // look at these
        ByteBuffer headerBuffer = ByteBuffer.allocate(4);
        readFully(headerBuffer);
        headerBuffer.flip();
        int readBufferSize = headerBuffer.getInt();

        // clean and beautiful
        ByteBuffer readBuffer = ByteBuffer.allocate(readBufferSize);
        readFully(readBuffer);
        readBuffer.flip();

        // blocks of code
        byte[] responseBytes = new byte[readBuffer.remaining()];
        readBuffer.get(responseBytes);
        ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(responseBytes));

        return (Response) ois.readObject();


    }

    private void readFully(ByteBuffer buffer) throws IOException {
        while (buffer.hasRemaining()) {
            int readBytes = channel.read(buffer);
            if (readBytes == 0) {
                try { Thread.sleep(10); } catch (InterruptedException ignored) {}
                continue;
            }
            if (readBytes == -1) {
                throw new IOException("Server closed connection");
            }
        }
    }
}

