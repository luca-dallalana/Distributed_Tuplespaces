package pt.ulisboa.tecnico.tuplespaces.frontend;

import java.io.IOException;

import io.grpc.BindableService;
import io.grpc.Server;
import io.grpc.ServerBuilder;

public class FrontEndMain {
    public static void main(String[] args) throws IOException, InterruptedException{

        System.out.println(FrontEndMain.class.getSimpleName());

        // receive and print arguments
        System.out.printf("Received %d arguments%n", args.length);
        for (int i = 0; i < args.length; i++) {
            System.out.printf("arg[%d] = %s%n", i, args[i]);
        }

        // check arguments
        if (args.length < 2) {
            System.err.println("Argument missing!");
            System.err.println("Usage: mvn exec:java -Dexec.args=<host:port localhost:port>");
            return;
        }

        final int port = Integer.parseInt(args[0]);
        final String host = args[1];

        final BindableService impl = new FrontEndImpl(host);
        Server server = ServerBuilder.forPort(port).addService(impl).build();

        server.start();
        server.awaitTermination();

    }


}