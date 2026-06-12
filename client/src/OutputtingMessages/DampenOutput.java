package OutputtingMessages;

/**
 * Silent implementation of OutputProvider used during script execution.
 * Suppresses standard prompts to keep the console clean, but reroutes errors to standard out.
 */
public class DampenOutput implements OutputProvider {

    @Override
    public void print(String output){
        //I have no mouth
    }

    @Override
    public void println(String output){
        //and I must scream
    }

    @Override
    public void printErr(String output){
        System.out.println(output);
    }
}
