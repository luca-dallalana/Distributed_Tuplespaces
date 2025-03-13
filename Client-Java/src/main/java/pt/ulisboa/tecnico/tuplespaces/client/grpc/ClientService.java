package pt.ulisboa.tecnico.tuplespaces.client.grpc;

import java.util.List;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import pt.ulisboa.tecnico.tuplespaces.centralized.contract.TupleSpacesOuterClass.*;
import pt.ulisboa.tecnico.tuplespaces.centralized.contract.TupleSpacesGrpc;
import io.grpc.Metadata;
import io.grpc.stub.MetadataUtils;


public class ClientService {

    private final ManagedChannel channel;
    private final int clientID;
    TupleSpacesGrpc.TupleSpacesBlockingStub stub;

    private static final boolean DEBUG_FLAG = (System.getProperty("debug") != null);
    static final Metadata.Key<String> DELAY_KEY =
    Metadata.Key.of("delay_key", Metadata.ASCII_STRING_MARSHALLER);


    // Enables debug messages when using -Ddebug flag
    public void debug(String debugMessage) {
            if (DEBUG_FLAG)
                System.err.println(debugMessage);
    }

    
    public ClientService(String host_port, int client_id) {
        this.clientID = client_id;
        this.channel = ManagedChannelBuilder.forTarget(host_port).usePlaintext().build();
        debug("Created the Client Channel");
        this.stub = TupleSpacesGrpc.newBlockingStub(channel);

        Metadata metadata = new Metadata();
        metadata.put(DELAY_KEY, "substituir pelo tempo de atraso");

        TupleSpacesGrpc.TupleSpacesBlockingStub stubWithHeader = 
        this.stub.withInterceptors(MetadataUtils.newAttachHeadersInterceptor((metadata)));

    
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
    public List<String> getTupleSpacesState(){
        getTupleSpacesStateRequest request = getTupleSpacesStateRequest.newBuilder().build();
        getTupleSpacesStateResponse response = stub.getTupleSpacesState(request);
        debug("Getting current TupleState");
        return response.getTupleList();
    }
    public void close(){
        channel.shutdown();
    }
}
