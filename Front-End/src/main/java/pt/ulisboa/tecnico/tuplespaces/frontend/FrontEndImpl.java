package pt.ulisboa.tecnico.tuplespaces.frontend;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.Metadata;
import io.grpc.stub.MetadataUtils;
import io.grpc.stub.StreamObserver;
import pt.ulisboa.tecnico.tuplespaces.centralized.contract.TupleSpacesGrpc;
import pt.ulisboa.tecnico.tuplespaces.centralized.contract.TupleSpacesOuterClass.PutRequest;
import pt.ulisboa.tecnico.tuplespaces.centralized.contract.TupleSpacesOuterClass.PutResponse;
import pt.ulisboa.tecnico.tuplespaces.centralized.contract.TupleSpacesOuterClass.ReadRequest;
import pt.ulisboa.tecnico.tuplespaces.centralized.contract.TupleSpacesOuterClass.ReadResponse;
import pt.ulisboa.tecnico.tuplespaces.centralized.contract.TupleSpacesOuterClass.TakeRequest;
import pt.ulisboa.tecnico.tuplespaces.centralized.contract.TupleSpacesOuterClass.TakeResponse;
import pt.ulisboa.tecnico.tuplespaces.centralized.contract.TupleSpacesOuterClass.getTupleSpacesStateRequest;
import pt.ulisboa.tecnico.tuplespaces.centralized.contract.TupleSpacesOuterClass.getTupleSpacesStateResponse;

public class FrontEndImpl extends TupleSpacesGrpc.TupleSpacesImplBase{
    private final TupleSpacesGrpc.TupleSpacesStub[] stubs;
    private final ManagedChannel[] channels;
    private final int numServers = 3;

    private static final boolean DEBUG_FLAG = (System.getProperty("debug") != null);
    int delayValue;
    static final Metadata.Key<String> SERVER_DELAY_KEY =
    Metadata.Key.of("server_delay_key", Metadata.ASCII_STRING_MARSHALLER);

    // Enables debug messages when using -Ddebug flag
    public void debug(String debugMessage) {
		if (DEBUG_FLAG)
			System.err.println(debugMessage);
	}

    public FrontEndImpl(ArrayList<String> host, int port){
        channels = new ManagedChannel[numServers];
        stubs = new TupleSpacesGrpc.TupleSpacesStub[numServers];
        for (int i = 0; i < numServers; i++) {
            String target = host.get(i);
			channels[i] = ManagedChannelBuilder.forTarget(target).usePlaintext().build();
            debug("Created channel:" + i);
			stubs[i] = TupleSpacesGrpc.newStub(channels[i]);
            debug("Created stub:" + i);
		}
    }

    private TupleSpacesGrpc.TupleSpacesStub[] getStubWithDelay(int delay) {
        if (delay <= 0) {
            return stubs; // Use normal stub if no delay
        }
        Metadata metadata = new Metadata();
        metadata.put(SERVER_DELAY_KEY, String.valueOf(delay));
        for (int i = 0; i < numServers; i++){
            stubs[i].withInterceptors(MetadataUtils.newAttachHeadersInterceptor(metadata));
        }
        return stubs;
    }

    @Override
    public void put(PutRequest request, StreamObserver<PutResponse> responseObserver){

        ResponseCollector collector = new ResponseCollector();
        delayValue = Integer.parseInt(HeaderFrontEndInterceptor.HEADER_VALUE_CONTEXT_KEY.get());
        debug("Received delay: " + delayValue);

        for(int i = 0; i < numServers; i++){
            getStubWithDelay(delayValue)[i].put(request,new PutObserver(collector));
        }

        try {
            collector.waitUntilReceived(3);
        } catch (InterruptedException e) {
            responseObserver.onError(e);
        }
        String response = collector.getResponses();
        System.out.println("response: " + response);
        responseObserver.onNext(PutResponse.getDefaultInstance());
        responseObserver.onCompleted();
    }

    @Override
    public void read(ReadRequest request, StreamObserver<ReadResponse> responseObserver){
        ResponseCollector collector = new ResponseCollector();
        delayValue = Integer.parseInt(HeaderFrontEndInterceptor.HEADER_VALUE_CONTEXT_KEY.get());
        debug("Received delay: " + delayValue);

        for(int i = 0; i < numServers; i++){
            getStubWithDelay(delayValue)[i].read(request,new ReadObserver(collector));
        }

        try {
            collector.waitUntilReceived(1);
        } catch (InterruptedException e) {
            responseObserver.onError(e);
        }
        String response = collector.getResponses();
        System.out.println("response: " + response);
        
        int endIndex = response.indexOf(">") + 1;
        response = response.substring(0, endIndex);
        ReadResponse readResponse = ReadResponse.newBuilder().setResult(response).build();
        
        responseObserver.onNext(readResponse);
        System.out.println("Sending response to client: " + readResponse.getResult());
        responseObserver.onCompleted();
       

    }

    @Override
    public void take(TakeRequest request, StreamObserver<TakeResponse> responseObserver){
        delayValue = Integer.parseInt(HeaderFrontEndInterceptor.HEADER_VALUE_CONTEXT_KEY.get());
        debug("Received delay: " + delayValue);

        
    }

    @Override
    public void getTupleSpacesState(getTupleSpacesStateRequest request, StreamObserver<getTupleSpacesStateResponse> responseObserver){
        ResponseCollector collector = new ResponseCollector();
        System.out.println("request: " + request);
        for(int i = 0; i < numServers; i++){
            stubs[i].getTupleSpacesState(request, new GetTupleSpacesStateObserver(collector));
        }

        try {
            collector.waitUntilReceived(3);
        } catch (InterruptedException e) {
            responseObserver.onError(e);
        }
        String response = collector.getResponses();
        System.out.println("current state: " + response);

        List<String> tuples = Arrays.asList(response.split("(?=<)"));
        getTupleSpacesStateResponse getStateResponse = getTupleSpacesStateResponse.newBuilder().addAllTuple(tuples).build();

        responseObserver.onNext(getStateResponse);
        //System.out.println("Sending Current State to client: " + getStateResponse.getTupleList());
        responseObserver.onCompleted();
    }

    public void exit(){
       
    }
}