package OutputtingMessages;

/**
 * Standard implementation of OutputProvider that prints directly to the console.
 */
public class ConsoleOutput implements OutputProvider{

    @Override
    public void print(String output){
        System.out.print(output);
    }

    @Override
    public void println(String output){
        System.out.println(output);
    }

    @Override
    public void printErr(String output){
        System.err.println(output);
    }
}
