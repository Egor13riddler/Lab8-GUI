package network;

import java.io.Serializable;

public class Request implements Serializable{
    private String commandName;
    private Serializable argument;
    private String username;
    private String password;

    public Request(String commandName){
        this.commandName = commandName;
    }

    public Request (String commandName, Serializable argument) {
        this.argument = argument;
        this.commandName = commandName;
    }

    public void setCredentials(String username, String password){
        this.username = username;
        this.password = password;
    }

    public String getCommandName() {return commandName;}
    public Serializable getArgument() {return argument;}
    public String getUsername() {return username;}
    public String getPassword() {return password;}
}
