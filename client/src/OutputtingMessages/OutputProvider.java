package OutputtingMessages;

/**
 * Provider for managing the flow of application output messages.
 */
public interface OutputProvider {

    void print(String output);
    void println(String output);
    void printErr(String output);

}
