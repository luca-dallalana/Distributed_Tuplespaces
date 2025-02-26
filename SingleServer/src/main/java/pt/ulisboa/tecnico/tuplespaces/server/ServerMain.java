package pt.ulisboa.tecnico.tuplespaces.server;



import java.io.IOException;

import io.grpc.BindableService;
import io.grpc.Server;
import io.grpc.ServerBuilder;

public class ServerMain {

    public static void main(String[] args) throws IOException, InterruptedException {

        System.out.println(ServerMain.class.getSimpleName());

        // receive and print arguments
        System.out.printf("Received %d arguments%n", args.length);
        for (int i = 0; i < args.length; i++) {
            System.out.printf("arg[%d] = %s%n", i, args[i]);
        }

        // check arguments
        if (args.length < 1) {
            System.err.println("Argument missing!");
            System.err.println("Usage: mvn exec:java -Dexec.args=<host:port>");
            return;
        }

        final int port = Integer.parseInt(args[0]);
        
        final BindableService impl = new ServerImpl();

        // Create a new server on port "port"
        Server server = ServerBuilder.forPort(port).addService(impl).build();

        server.start();
        
        System.out.println("Server started");

        server.awaitTermination();



    }
}

