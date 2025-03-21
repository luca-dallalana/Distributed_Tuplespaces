package pt.ulisboa.tecnico.tuplespaces.client;

import pt.ulisboa.tecnico.tuplespaces.client.grpc.ClientService;

import java.util.Scanner;

public class CommandProcessor {

    private static final String SPACE = " ";
    private static final String BGN_TUPLE = "<";
    private static final String END_TUPLE = ">";
    private static final String PUT = "put";
    private static final String READ = "read";
    private static final String TAKE = "take";
    private static final String SLEEP = "sleep";
    private static final String EXIT = "exit";
    private static final String GET_TUPLE_SPACES_STATE = "getTupleSpacesState";

    private final ClientService clientService;

    public CommandProcessor(ClientService clientService) {
        this.clientService = clientService;
    }

    void parseInput() {

        Scanner scanner = new Scanner(System.in);
        boolean exit = false;

        while (!exit) {
            System.out.print("> ");
            String line = scanner.nextLine().trim();
            String[] split = line.split(SPACE);
             switch (split[0]) {
                case PUT:
                    this.put(split);
                    break;

                case READ:
                    this.read(split);
                    break;

                case TAKE:
                    this.take(split);
                    break;

                case GET_TUPLE_SPACES_STATE:
                    this.getTupleSpacesState();
                    break;

                case SLEEP:
                    this.sleep(split);
                    break;

                case EXIT:
                    exit = true;
                    break;

                default:
                    this.printUsage();
                    break;
             }
        }
        scanner.close();
        // Calls the clientService method to close the created channel
        this.clientService.close();
    }

    private void put(String[] split){

        // check if input is valid
        if (!this.inputIsValid(split)) {
            this.printUsage();
            return;
        }
        
        // get the tuple
        String tuple = split[1];
        String delay = extractDelay(split);

        // put the tuple
        this.clientService.put(tuple, delay);
        System.out.println("OK\n");
        clientService.debug("New tuple from PutRequest:" + tuple);

    }

    private void read(String[] split){
        // check if input is valid
        if (!this.inputIsValid(split)) {
            this.printUsage();
            return;
        }
        
        // get the tuple
        String tuple = split[1];
        String delay = extractDelay(split);

        String readTuple = this.clientService.read(tuple, delay);
        if (readTuple != null) { // read the tuple
            System.out.println("OK");
            clientService.debug("New tuple from ReadRequest:" + tuple + "\n");
            System.out.println(readTuple + "\n");
        }
        
    }


    private void take(String[] split){
         // check if input is valid
        if (!this.inputIsValid(split)) {
            this.printUsage();
            return;
        }
        
        // get the tuple
        String tuple = split[1];
        String delay = extractDelay(split);

        String takenTuple = this.clientService.take(tuple, delay);
        // take the tuple
        if (takenTuple != null){
            System.out.println("OK");
            clientService.debug("New tuple from TakeRequest:" + tuple);
            System.out.println(takenTuple + "\n");
        }
    }

    private void getTupleSpacesState(){

        // get the tuple spaces state
        System.out.println("OK");
        System.out.println(this.clientService.getTupleSpacesState() + "\n");

    }

    private void sleep(String[] split) {
      if (split.length != 2){
        this.printUsage();
        return;
      }
      Integer time;

      // checks if input String can be parsed as an Integer
      try {
         time = Integer.parseInt(split[1]);
      } catch (NumberFormatException e) {
        this.printUsage();
        return;
      }

      try {
        Thread.sleep(time*1000);
      } catch (InterruptedException e) {
        throw new RuntimeException(e);
      }
    }

    private void printUsage() {
        System.out.println("Usage:\n" +
                "- put <element[,more_elements]>\n" +
                "- read <element[,more_elements]>\n" +
                "- take <element[,more_elements]>\n" +
                "- getTupleSpacesState <server>\n" +
                "- sleep <integer>\n" +
                "- exit\n");
    }

    private boolean inputIsValid(String[] input){
        if (input.length < 2 
            ||
            !input[1].substring(0,1).equals(BGN_TUPLE) 
            || 
            !input[1].endsWith(END_TUPLE)
            || 
            input.length > 5
            ) {
            return false;
        }
        else {
            return true;
        }
    }

    private String extractDelay(String[] split) {
        if (split.length == 5) {
            try {
                int delay1 = Integer.parseInt(split[2]);
                int delay2 = Integer.parseInt(split[3]);
                int delay3 = Integer.parseInt(split[4]);

                return delay1 + " " + delay2 + " " + delay3;
            } catch (NumberFormatException e) {
                System.err.println("Invalid delay value.");
            }
        }
        return "";
    }
}
