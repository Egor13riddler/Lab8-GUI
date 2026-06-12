
import ClientManagers.*;
import ConcreteCommands.*;
import Managers.*;
import MovieCreation.ConsoleMovieDescription;
import OutputtingMessages.ConsoleOutput;
import network.Request;
import network.Response;
import network.ResponseStatus;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.channels.SocketChannel;
import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class ClientBootstrapper {
    public static void main(String[] args) {
        Scanner consoleScanner = new Scanner(System.in);
        SocketChannel sc = null;

        while (sc == null) {
            try {
                sc = SocketChannel.open();
                sc.configureBlocking(false);
                System.out.print("Connecting to server...");
                sc.connect(new InetSocketAddress("localhost", 38142));

                while (!sc.finishConnect()) {
                    try { Thread.sleep(10); } catch (InterruptedException ignored) {}
                }
                System.out.println("\nConnection established! Welcome to the Movie Manager.");

            } catch (IOException e) {
                System.out.println("\nServer is currently offline or unreachable.");
                System.out.print("Would you like to reconnect? [Y/N]: ");

                try {
                    String ans = consoleScanner.nextLine().trim().toUpperCase();
                    if (!ans.equals("Y")) {
                        System.out.println("Shutting down client...");
                        return;
                    }
                } catch (NoSuchElementException ex) {
                    System.out.println("\nShutting down client...");
                    return;
                }
                sc = null;
            }
        }

        try {
            CommandManager commandManager = new CommandManager();
            ClientRouter clientRouter = new ClientRouter(sc);
            ProxyCollectionManager pcm = new ProxyCollectionManager(clientRouter);
            registerAllCommands(commandManager);

            ConsoleMovieDescription movieDescription = new ConsoleMovieDescription();
            Context context = new Context(pcm, movieDescription, new ConsoleOutput(), commandManager);

            if (authenticateUser(consoleScanner, clientRouter, pcm)) {
                System.out.println("Type 'help' to see available commands.");
                runInteractiveLoop(context, movieDescription);
            }

            sc.close();
        } catch (Exception e) {
            System.out.println("\nClient connection lost or fatal error occurred.");
        }
    }

    private static boolean authenticateUser(Scanner consoleScanner, ClientRouter clientRouter, ProxyCollectionManager pcm) {
        while (true) {
            System.out.println("\n--- Authorization ---");
            System.out.println("1. Login");
            System.out.println("2. Register");
            System.out.println("3. Exit");
            System.out.print("Choose an option (pick number): ");

            try {
                String choice = consoleScanner.nextLine().trim();
                if (choice.equals("3")) return false;

                if (choice.equals("1") || choice.equals("2")) {
                    System.out.print("Enter username: ");
                    String username;

                    try {
                        username = consoleScanner.nextLine().trim();
                    } catch (NoSuchElementException e) {
                        System.out.println("\nInput aborted. Returning to menu...");
                        consoleScanner = new Scanner(System.in);
                        continue;
                    }

                    String password;
                    if (choice.equals("2")) {
                        password = promptForValidPassword(consoleScanner);
                        if (password == null) {
                            consoleScanner = new Scanner(System.in);
                            continue;
                        }
                    } else {
                        System.out.print("Enter password: ");
                        password = consoleScanner.nextLine().trim();
                    }

                    String command = choice.equals("1") ? "login" : "register";

                    try {
                        Request authRequest = new Request(command, null);
                        authRequest.setCredentials(username, password);

                        Response response = clientRouter.sendAndReceive(authRequest);

                        if (response.getStatus() == ResponseStatus.OK) {
                            System.out.println("Success! Logged in as " + username);
                            pcm.setCredentials(username, password);
                            return true;
                        } else {
                            System.out.println("Error: " + response.getMessage());
                        }
                    } catch (Exception e) {
                        System.out.println("Network error during authorization.");
                    }
                } else {
                    System.out.println("Invalid option.");
                }
            } catch (NoSuchElementException e) {
                System.out.println("\nAuthorization aborted. Exiting...");
                return false;
            }
        }
    }

    private static String promptForValidPassword(Scanner consoleScanner) {
        String password;
        while (true) {
            System.out.print("Enter a new password: ");
            try {
                password = consoleScanner.nextLine().trim();
            } catch (NoSuchElementException e) {
                System.out.println("\nPassword input aborted.");
                return null;
            }

            if (password.matches("(?=.*[A-Z])(?=.*\\d)(?=.*[!@$]).{8,}")) {
                return password;
            } else {
                System.out.println("Invalid password format!");
                System.out.println("It must be at least 8 characters long and contain:");
                System.out.println("- At least 1 uppercase letter");
                System.out.println("- At least 1 digit");
                System.out.println("- At least 1 special character (!, @, or $)");
                System.out.println("Please try again.\n");
            }
        }
    }

    private static void registerAllCommands(CommandManager cm) {
        cm.registerCommand(new AddCommand());
        cm.registerCommand(new ShowCommand());
        cm.registerCommand(new ClearCommand());
        cm.registerCommand(new MinByOscarsCountCommand());
        cm.registerCommand(new ExecuteScriptCommand());
        cm.registerCommand(new RemoveByIdCommand());
        cm.registerCommand(new InfoCommand());
        cm.registerCommand(new PrintAscendingCommand());
        cm.registerCommand(new FilterStartsWithNameCommand());
        cm.registerCommand(new RemoveGreaterCommand());
        cm.registerCommand(new RemoveLowerCommand());
        cm.registerCommand(new HelpCommand());
        cm.registerCommand(new SaveCommand());
        cm.registerCommand(new AddIfMinCommand());
        cm.registerCommand(new UpdateIdCommand());
        cm.registerCommand(new ExitCommand());
    }

    private static void runInteractiveLoop(Context context, ConsoleMovieDescription movieDescription) {
        Scanner sc = new Scanner(System.in);
        CommandManager cm = context.getCommandManager();

        while (true) {
            System.out.print("> ");
            try {
                if (!sc.hasNextLine()) {
                    System.out.println("\nShutting down...");
                    return;
                }

                String[] line = sc.nextLine().trim().split("\\s+");
                String command = line[0];

                if (command.isEmpty()) continue;

                if (command.equals("exit")) {
                    System.out.println("Closing client...");
                    return;
                }

                String[] arguments = Arrays.copyOfRange(line, 1, line.length);

                try {
                    cm.executeCommand(command, arguments, context);
                } catch (NoSuchElementException e) {
                    System.out.println("Command input interrupted. Returning to main menu.");
                    sc = new Scanner(System.in);
                    movieDescription.resetScanner();
                }

            } catch (IllegalArgumentException iae) {
                System.out.println(iae.getMessage());
            }
        }
    }
}