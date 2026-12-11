package ca.hccis.clubdues.entity;

/**
 * Entity class to hold the attributes of the external API call.
 *
 * @author Sybil
 */
public class ExternalApiEntity {

    private String input;
    private String output;

    public String getInput() {
        return input;
    }

    public void setInput(String input) {
        this.input = input;
    }

    public String getOutput() {
        return output;
    }

    public void setOutput(String output) {
        this.output = output;
    }
}