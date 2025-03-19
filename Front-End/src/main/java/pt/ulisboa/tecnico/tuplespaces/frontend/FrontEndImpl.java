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
    TupleSpacesGrpc.TupleSpacesStub[] stubsWithHeader;
    private final ManagedChannel[] channels;
    private final int numServers = 3;

    private static final boolean DEBUG_FLAG = (System.getProperty("debug") != null);
    String delayString;
    static final Metadata.Key<String> DELAY1_KEY =
    Metadata.Key.of("delay1_key", Metadata.ASCII_STRING_MARSHALLER);
    static final Metadata.Key<String> DELAY2_KEY =
    Metadata.Key.of("delay1_key", Metadata.ASCII_STRING_MARSHALLER);
    static final Metadata.Key<String> DELAY3_KEY =
    Metadata.Key.of("delay1_key", Metadata.ASCII_STRING_MARSHALLER);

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

    private TupleSpacesGrpc.TupleSpacesStub[] getStubWithDelay(String[] delayValues) {
        if (delayValues.length == 0) {
            return stubs; // Use normal stub if no delay
        }
        int delayValue1 = Integer.parseInt(delayValues[0]);
        int delayValue2 = Integer.parseInt(delayValues[1]);
        int delayValue3 = Integer.parseInt(delayValues[2]);

        Metadata metadata1 = new Metadata();
        metadata1.put(DELAY1_KEY, String.valueOf(delayValue1));
        Metadata metadata2 = new Metadata();
        metadata2.put(DELAY2_KEY, String.valueOf(delayValue2));
        Metadata metadata3 = new Metadata();
        metadata3.put(DELAY3_KEY, String.valueOf(delayValue3));
        
        stubsWithHeader[0] = stubs[0].withInterceptors(MetadataUtils.newAttachHeadersInterceptor(metadata1));
        stubsWithHeader[1] = stubs[1].withInterceptors(MetadataUtils.newAttachHeadersInterceptor(metadata2));
        stubsWithHeader[2] = stubs[2].withInterceptors(MetadataUtils.newAttachHeadersInterceptor(metadata3));

        return stubsWithHeader;
    }

    @Override
    public void put(PutRequest request, StreamObserver<PutResponse> responseObserver){

        ResponseCollector collector = new ResponseCollector();
        delayString = HeaderFrontEndInterceptor.HEADER_VALUE_CONTEXT_KEY.get();
        String[] splitDelay = delayString.split(" ");
        debug("Received delay: " + delayString);
        for(int i = 0; i < numServers; i++){
            getStubWithDelay(splitDelay)[i].put(request,new PutObserver(collector)); // nao gosto dessa implementacao, chama de forma redundante a funcao aux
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
        delayString = HeaderFrontEndInterceptor.HEADER_VALUE_CONTEXT_KEY.get();
        String[] splitDelay = delayString.split(" ");
        debug("Received delay: " + delayString);
        for(int i = 0; i < numServers; i++){
            getStubWithDelay(splitDelay)[i].read(request,new ReadObserver(collector));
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
        delayString = HeaderFrontEndInterceptor.HEADER_VALUE_CONTEXT_KEY.get();
        String[] splitDelay = delayString.split(" ");
        debug("Received delay: " + delayString);
        debug("Received delay: " + delayString);

        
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