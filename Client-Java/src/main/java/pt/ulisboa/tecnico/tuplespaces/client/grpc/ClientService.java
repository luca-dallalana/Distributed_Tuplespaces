package pt.ulisboa.tecnico.tuplespaces.client.grpc;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import pt.ulisboa.tecnico.tuplespaces.centralized.contract.TupleSpacesOuterClass.*;
import pt.ulisboa.tecnico.tuplespaces.centralized.contract.TupleSpacesGrpc;


public class ClientService {

    private final ManagedChannel channel;
    private final int clientID;
    TupleSpacesGrpc.TupleSpacesBlockingStub stub;

    private static final boolean DEBUG_FLAG = (System.getProperty("debug") != null);

    // Enables debug messages when using -Ddebug flag
    public void debug(String debugMessage) {
            if (DEBUG_FLAG)
                System.err.println(debugMessage);
    }


    public ClientService(String host_port, int client_id) {
        this.clientID = client_id;
        this.channel = ManagedChannelBuilder.forTarget(host_port).usePlaintext().build();
        this.stub = TupleSpacesGrpc.newBlockingStub(channel);
    
    }

    public String read(String tuple){
        ReadRequest request = ReadRequest.newBuilder().setSearchPattern(tuple).build();
        ReadResponse response = this.stub.read(request);
        debug("Searching" + tuple);
        return response.getResult();
    }
    public void put(String tuple){
        PutRequest request = PutRequest.newBuilder().setNewTuple(tuple).build();
        stub.put(request);
        debug("Putting tuple:" + tuple);
    }
    public String take(String tuple){
        TakeRequest request = TakeRequest.newBuilder().setSearchPattern(tuple).build();
        TakeResponse response = stub.take(request);
        debug("Removing" + tuple);
        return response.getResult();
    }
    public void getTupleSpacesState(){
        getTupleSpacesStateRequest request = getTupleSpacesStateRequest.newBuilder().build();
        getTupleSpacesStateResponse response = stub.getTupleSpacesState(request);
        System.out.println("Tuple Spaces State: " + response.getTupleList());
    }
    public void close(){
        channel.shutdown();
    }
}
