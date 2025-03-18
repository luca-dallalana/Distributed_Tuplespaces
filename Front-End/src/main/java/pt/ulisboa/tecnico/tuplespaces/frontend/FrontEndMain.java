package pt.ulisboa.tecnico.tuplespaces.frontend;

import java.io.IOException;
import java.util.ArrayList;

import io.grpc.BindableService;
import io.grpc.Server;
import io.grpc.ServerBuilder;
import io.grpc.ServerInterceptors;

public class FrontEndMain {

    private static final boolean DEBUG_FLAG = (System.getProperty("debug") != null);

    // Enables debug messages when using -Ddebug flag
    private static void debug(String debugMessage) {
		if (DEBUG_FLAG)
			System.err.println(debugMessage);
	}

    public static void main(String[] args) throws IOException, InterruptedException{

        System.out.println(FrontEndMain.class.getSimpleName());

        // receive and print arguments
        debug(String.format("Received %d arguments%n", args.length));
        for (int i = 0; i < args.length; i++) {
            debug(String.format("arg[%d] = %s%n", i, args[i]));
        }

        // check arguments
        if (args.length < 4) {
            System.err.println("Argument missing!");
            System.err.println("Usage: mvn exec:java -Dexec.args=<host:port localhost:port>");
            return;
        }

        final int port = Integer.parseInt(args[0]);

        ArrayList<String> host = new ArrayList<String>();
        host.add(args[1]);
        host.add(args[2]);
        host.add(args[3]);

        final BindableService impl = new FrontEndImpl(host, port);
        Server frontend = ServerBuilder.forPort(port).addService(ServerInterceptors.intercept(impl, new HeaderFrontEndInterceptor())).build();
        debug("Built FrontEnd");

        frontend.start();
        debug("Started FrontEnd");
        frontend.awaitTermination();

    }


}