package pt.ulisboa.tecnico.tuplespaces.server;



import java.io.IOException;

import io.grpc.BindableService;
import io.grpc.Server;
import io.grpc.ServerBuilder;
import io.grpc.ServerInterceptors;

public class ServerMain {

    private static final boolean DEBUG_FLAG = (System.getProperty("debug") != null);

    // Enables debug messages when using -Ddebug flag
    private static void debug(String debugMessage) {
		if (DEBUG_FLAG)
			System.err.println(debugMessage);
	}

    public static void main(String[] args) throws IOException, InterruptedException {

        System.out.println(ServerMain.class.getSimpleName());

        // receive and print arguments
		debug(String.format("Received %d arguments", args.length));
		for (int i = 0; i < args.length; i++) {
			debug(String.format("arg[%d] = %s", i, args[i]));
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
        Server server = ServerBuilder.forPort(port).addService(ServerInterceptors.intercept(impl, new HeaderServerInterceptor())).build();
        debug("Built server");

        server.start(); 
        debug("Started server");

        server.awaitTermination();



    }
}

