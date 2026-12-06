package view;

// Custom runtime exception used to handle global back navigation throughout the CLI.
public class K2636550_BackException extends RuntimeException {
    public K2636550_BackException() {
        super("Back navigation requested");
    }
}
