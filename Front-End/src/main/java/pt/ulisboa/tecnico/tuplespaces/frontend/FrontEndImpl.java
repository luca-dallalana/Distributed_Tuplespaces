package pt.ulisboa.tecnico.tuplespaces.frontend;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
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
    String headerValue;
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

    @Override
    public void put(PutRequest request, StreamObserver<PutResponse> responseObserver){

        ResponseCollector collector = new ResponseCollector();
        headerValue = HeaderServerInterceptor.HEADER_VALUE_CONTEXT_KEY.get();
        for(int i = 0; i < numServers; i++){
            stubs[i].put(request,new PutObserver(collector));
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
        headerValue = HeaderServerInterceptor.HEADER_VALUE_CONTEXT_KEY.get();
        for(int i = 0; i < numServers; i++){
            stubs[i].read(request,new ReadObserver(collector));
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
        headerValue = HeaderServerInterceptor.HEADER_VALUE_CONTEXT_KEY.get();
        
    }

    @Override
    public void getTupleSpacesState(getTupleSpacesStateRequest request, StreamObserver<getTupleSpacesStateResponse> responseObserver){
        ResponseCollector collector = new ResponseCollector();
        headerValue = HeaderServerInterceptor.HEADER_VALUE_CONTEXT_KEY.get();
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