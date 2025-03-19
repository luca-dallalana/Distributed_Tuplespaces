package pt.ulisboa.tecnico.tuplespaces.client.grpc;

import java.util.List;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.Metadata;
import io.grpc.stub.MetadataUtils;
import pt.ulisboa.tecnico.tuplespaces.centralized.contract.TupleSpacesGrpc;
import pt.ulisboa.tecnico.tuplespaces.centralized.contract.TupleSpacesOuterClass.*;
import pt.ulisboa.tecnico.tuplespaces.centralized.contract.TupleSpacesOuterClass.PutRequest;
import pt.ulisboa.tecnico.tuplespaces.centralized.contract.TupleSpacesOuterClass.ReadRequest;
import pt.ulisboa.tecnico.tuplespaces.centralized.contract.TupleSpacesOuterClass.ReadResponse;
import pt.ulisboa.tecnico.tuplespaces.centralized.contract.TupleSpacesOuterClass.TakeRequest;
import pt.ulisboa.tecnico.tuplespaces.centralized.contract.TupleSpacesOuterClass.TakeResponse;
import pt.ulisboa.tecnico.tuplespaces.centralized.contract.TupleSpacesOuterClass.getTupleSpacesStateRequest;
import pt.ulisboa.tecnico.tuplespaces.centralized.contract.TupleSpacesOuterClass.getTupleSpacesStateResponse;


public class ClientService {

    private final ManagedChannel channel;
    private final int clientID;
    TupleSpacesGrpc.TupleSpacesBlockingStub stub;
    TupleSpacesGrpc.TupleSpacesBlockingStub stubWithHeader;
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
    }

    private TupleSpacesGrpc.TupleSpacesBlockingStub getStubWithDelay(String delay) {
        if (delay.length() == 0) {
            return this.stub; // Use normal stub if no delay
        }
        Metadata metadata = new Metadata();
        metadata.put(DELAY_KEY, delay);
        stubWithHeader = stub.withInterceptors(MetadataUtils.newAttachHeadersInterceptor(metadata));
        return this.stubWithHeader;
    }
    public String read(String tuple, String delaySeconds){
        ReadRequest request = ReadRequest.newBuilder().setSearchPattern(tuple).build();
        ReadResponse response = getStubWithDelay(delaySeconds).read(request);
        debug("Searching" + tuple);
        return response.getResult();
    }
    public void put(String tuple, String delaySeconds){
        PutRequest request = PutRequest.newBuilder().setNewTuple(tuple).build();
        getStubWithDelay(delaySeconds).put(request);
        debug("Putting tuple:" + tuple);
    }
    public String take(String tuple, String delaySeconds){
        TakeRequest request = TakeRequest.newBuilder().setSearchPattern(tuple).setClientId(clientID).build();
        TakeResponse response = getStubWithDelay(delaySeconds).take(request);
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
