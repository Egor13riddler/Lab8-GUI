import Database.DatabaseManager;
import ServerManagers.RequestHandler;
import ServerManagers.ServerCollectionManager;
import ServerManagers.ServerRouter;

import java.io.BufferedReader;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ForkJoinPool;
import java.util.logging.Logger;

public class ServerBootstrapper {

    private static final Logger logger = Logger.getLogger(ServerBootstrapper.class.getName());

    private static final ForkJoinPool readPool = new ForkJoinPool();

    private static final ExecutorService processPool = Executors.newFixedThreadPool(10);

    public static void main(String[] args) {
        DatabaseManager dbManager = new DatabaseManager();
        dbManager.testConnection();

        ServerCollectionManager serverCollectionManager = new ServerCollectionManager(dbManager);
        RequestHandler requestHandler = new RequestHandler(serverCollectionManager, dbManager);

        startConsoleThread();

        try (ServerSocket serverSocket = new ServerSocket(38142)) {
            logger.info("Server initialized on port 6789. Waiting for clients...");

            while (true) {
                Socket clientSocket = serverSocket.accept();
                logger.info("New client connected: " + clientSocket.getInetAddress());

                ServerRouter serverRouter = new ServerRouter(clientSocket);

                listenForClientAsync(clientSocket, serverRouter, requestHandler);
            }
        } catch (Exception e) {
            logger.severe("Critical server error: " + e.getMessage());
        } finally {
            processPool.shutdown();
        }
    }

    private static void listenForClientAsync(Socket clientSocket, ServerRouter router, RequestHandler requestHandler) {

        CompletableFuture.supplyAsync(() -> {
                    try {
                        return router.receive();
                    } catch (EOFException e) {
                        throw new CompletionException(new RuntimeException("Client disconnected gracefully."));
                    } catch (Exception e) {
                        throw new CompletionException(e);
                    }
                }, readPool)

                .thenApplyAsync(request -> {
                    logger.info("Processing command: '" + request.getCommandName() + "' from " + clientSocket.getInetAddress());
                    return requestHandler.handle(request);
                }, processPool)

                .thenAccept(response -> {
                    Thread sendThread = new Thread(() -> {
                        try {
                            router.send(response);
                            logger.info("Response sent to " + clientSocket.getInetAddress());

                            listenForClientAsync(clientSocket, router, requestHandler);

                        } catch (IOException e) {
                            logger.warning("Failed to send response. Client disconnected.");
                        }
                    });

                    sendThread.start();
                })

                .exceptionally(ex -> {
                    logger.info(ex.getCause() != null ? ex.getCause().getMessage() : "Connection closed.");
                    try {
                        clientSocket.close();
                    } catch (IOException ignored) {}
                    return null;
                });
    }

    private static void startConsoleThread() {
        Thread consoleThread = new Thread(() -> {
            BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
            try {
                while (true) {
                    if (reader.ready()) {
                        String rawInput = reader.readLine();

                        if (rawInput == null) {
                            logger.info("Console input closed. Shutting down server safely...");
                            processPool.shutdown();
                            System.exit(0);
                        }

                        String input = rawInput.trim();
                        if (input.equals("exit")) {
                            logger.info("Shutting down server safely...");
                            processPool.shutdown();
                            System.exit(0);
                        } else {
                            logger.warning("Unknown server command. Available: 'exit'");
                        }
                    }
                    Thread.sleep(50);
                }
            } catch (Exception e) {
                logger.severe("Console thread crashed: " + e.getMessage());
            }
        });
        consoleThread.setDaemon(true);
        consoleThread.start();
    }
}