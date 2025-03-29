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
import pt.ulisboa.tecnico.tuplespaces.centralized.contract.TupleSpacesOuterClass;
import pt.ulisboa.tecnico.tuplespaces.centralized.contract.TupleSpacesOuterClass.PutRequest;
import pt.ulisboa.tecnico.tuplespaces.centralized.contract.TupleSpacesOuterClass.PutResponse;
import pt.ulisboa.tecnico.tuplespaces.centralized.contract.TupleSpacesOuterClass.ReadRequest;
import pt.ulisboa.tecnico.tuplespaces.centralized.contract.TupleSpacesOuterClass.ReadResponse;
import pt.ulisboa.tecnico.tuplespaces.centralized.contract.TupleSpacesOuterClass.TakeRequest;
import pt.ulisboa.tecnico.tuplespaces.centralized.contract.TupleSpacesOuterClass.TakeResponse;
import pt.ulisboa.tecnico.tuplespaces.centralized.contract.TupleSpacesOuterClass.enterTakeRequest;
import pt.ulisboa.tecnico.tuplespaces.centralized.contract.TupleSpacesOuterClass.exitTakeRequest;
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

    // Enables debug messages when using -Ddebug flag
    public void debug(String debugMessage) {
		if (DEBUG_FLAG)
			System.err.println(debugMessage);
	}

    public FrontEndImpl(ArrayList<String> host, int port){
        channels = new ManagedChannel[numServers];
        stubs = new TupleSpacesGrpc.TupleSpacesStub[numServers];
        stubsWithHeader = new TupleSpacesGrpc.TupleSpacesStub[numServers];
        for (int i = 0; i < numServers; i++) {
            String target = host.get(i);
			channels[i] = ManagedChannelBuilder.forTarget(target).usePlaintext().build();
            debug("Created channel:" + i);
			stubs[i] = TupleSpacesGrpc.newStub(channels[i]);
            debug("Created stub:" + i);
		}
    }

    private TupleSpacesGrpc.TupleSpacesStub getStubWithDelay(String delayValue, int index) {
        if (delayValue == "") {
            return stubs[index]; // Use normal stub if no delay
        }

        int delayValueNum = Integer.parseInt(delayValue);
        Metadata metadata1 = new Metadata();
        metadata1.put(DELAY1_KEY, String.valueOf(delayValueNum));
                
        stubsWithHeader[index] = stubs[index].withInterceptors(MetadataUtils.newAttachHeadersInterceptor(metadata1));

        return stubsWithHeader[index];
    }

    @Override
    public void put(PutRequest request, StreamObserver<PutResponse> responseObserver){

        ResponseCollector collector = new ResponseCollector();
        delayString = HeaderFrontEndInterceptor.HEADER_VALUE_CONTEXT_KEY.get();
        if (delayString == null) {
            delayString = "";
        }
        String[] splitDelay = delayString.split(" ");

        debug("Received delay: " + delayString);
        for(int i = 0; i < numServers; i++){
            if (splitDelay.length == 3) {
                getStubWithDelay(splitDelay[i], i).put(request,new PutObserver(collector)); 
            } else{
                getStubWithDelay("", i).put(request,new PutObserver(collector));
            }
        } 
        try {
            collector.waitUntilReceived(numServers);
        } catch (InterruptedException e) {
            responseObserver.onError(e);
        }
        String response = collector.getResponses();
        debug("Put response: " + response);
        
        responseObserver.onNext(PutResponse.getDefaultInstance());
        responseObserver.onCompleted();
    }

    @Override
    public void read(ReadRequest request, StreamObserver<ReadResponse> responseObserver){
        ResponseCollector collector = new ResponseCollector();
        delayString = HeaderFrontEndInterceptor.HEADER_VALUE_CONTEXT_KEY.get();
        if (delayString == null) {
            delayString = "";
        }
        String[] splitDelay = delayString.split(" ");
        debug("Received delay: " + delayString);
        for(int i = 0; i < numServers; i++){
            if (splitDelay.length == 3) {
                getStubWithDelay(splitDelay[i], i).read(request,new ReadObserver(collector)); 
            } else{
                getStubWithDelay("", i).read(request,new ReadObserver(collector));
            }
        } 
        
        try {
            collector.waitUntilReceived(1);
        } catch (InterruptedException e) {
            responseObserver.onError(e);
        }
        String response = collector.getResponses();
        debug("Read response: " + response);
        
        int endIndex = response.indexOf(">") + 1;
        response = response.substring(0, endIndex);
        ReadResponse readResponse = ReadResponse.newBuilder().setResult(response).build();
        
        responseObserver.onNext(readResponse);
        debug("Sending read response to client: " + readResponse.getResult());
        responseObserver.onCompleted();
       

    }

    @Override
    public void take(TakeRequest request, StreamObserver<TakeResponse> responseObserver){
        
        delayString = HeaderFrontEndInterceptor.HEADER_VALUE_CONTEXT_KEY.get();
        if (delayString == null) {
            delayString = "";
        }
        String[] splitDelay = delayString.split(" ");
        debug("Received delay: " + delayString);
        
        ResponseCollector enterTakeCollector = new ResponseCollector();
        int client_id = request.getClientId();
        String searchPattern = request.getSearchPattern();

        // calculates voter set (2 replicas)
        int[] voterSet = {client_id % 3, (client_id + 1) % 3};

        int backoffTime = 100;
        boolean foundIntersection = false;

        while(!foundIntersection){
            enterTakeRequest enterTake = enterTakeRequest.newBuilder()
            .setSearchPattern(searchPattern)
            .build();

            // sends request to enter critical section to the replicas in its voting set
            for (int replicaId : voterSet) {
                debug("Sending enter critical section request to replica: " + replicaId);
                stubs[replicaId].enterTake(enterTake, new EnterTakeObserver(enterTakeCollector));
            }
            
            // waits for response of the 2 replicas
            try {
                enterTakeCollector.waitUntilReceived(2);
            } catch (InterruptedException e) {
                responseObserver.onError(e);
                return;
            }
            
            debug("Access to critical section was granted");
            response = enterTakeCollector.getResponses();
            
            String intersection = getIntersection(response);

            if (intersection.isEmpty()) {
                ResponseCollector takeCollector = new ResponseCollector();
                // sends request with null content so server unlocks the tuples
                exitTakeRequest exitTake = TupleSpacesOuterClass.exitTakeRequest.newBuilder().setSearchPattern("")
                .setClientId(clientId)
                .build();

                for(int i = 0; i < numServers; i++){
                    debug("Sending take request to replica: " + i);
                    if (splitDelay.length == 3) {
                        getStubWithDelay(splitDelay[i], i).exitTake(exitTake,new ExitTakeObserver(takeCollector)); 
                    } else{
                        getStubWithDelay("", i).exitTake(exitTake,new ExitTakeObserver(takeCollector));
                    }
                } 

                try {
                    debug("Intersection not found, applying exponential backoff: " + backoffTime + "ms");
                    Thread.sleep(backoffTime);
                } catch (InterruptedException e) {
                    responseObserver.onError(e);
                    return;
                }
                backoffTime *= 2; 
                continue;
            }
            
            foundIntersection = true;
        }

        // after being granted access to the critical section, sends take request to all replicas
        ResponseCollector takeCollector = new ResponseCollector();
        exitTakeRequest exitTake = TupleSpacesOuterClass.exitTakeRequest.newBuilder().setSearchPattern(searchPattern).setClientId(client_id).build();
        for(int i = 0; i < numServers; i++){
            debug("Sending take request to replica: " + i);
            if (splitDelay.length == 3) {
                getStubWithDelay(splitDelay[i], i).exitTake(exitTake,new ExitTakeObserver(takeCollector)); 
            } else{
                getStubWithDelay("", i).exitTake(exitTake,new ExitTakeObserver(takeCollector));
            }
        } 

        // waits for confirmation that the tuple was removed in all replicas
        try {
            takeCollector.waitUntilReceived(numServers); 
        } catch (InterruptedException e) {
            responseObserver.onError(e);
        }
        debug("Take operation completed in all replicas");
        String response = takeCollector.getResponses();
        int endIndex = response.indexOf(">") + 1;
        response = response.substring(0, endIndex);

        TakeResponse takeResponse = TakeResponse.newBuilder().setResult(response).build();
        responseObserver.onNext(takeResponse);
        responseObserver.onCompleted();

    }

    @Override
    public void getTupleSpacesState(getTupleSpacesStateRequest request, StreamObserver<getTupleSpacesStateResponse> responseObserver){
        ResponseCollector collector = new ResponseCollector();
        debug("request: " + request);

        for(int i = 0; i < numServers; i++){
            stubs[i].getTupleSpacesState(request, new GetTupleSpacesStateObserver(collector));
        }

        // waits for all replicas to send their current state
        try {
            collector.waitUntilReceived(numServers);
        } catch (InterruptedException e) {
            responseObserver.onError(e);
        }
        String response = collector.getResponses();
        debug("current state: " + response);
 
        // combines the state of all replicas in a list
        List<String> tuples = Arrays.asList(response.split("(?=<)"));
        getTupleSpacesStateResponse getStateResponse = getTupleSpacesStateResponse.newBuilder().addAllTuple(tuples).build();

        responseObserver.onNext(getStateResponse);

        responseObserver.onCompleted();
    }

    public String getIntersection(String responses){
        // Creates an array with the responses content
        String[] elements = responses.split(" ");
        
        Set<String> intersectionSet = new HashSet<>(Arrays.asList(elements[0].split("/")));

        for (int i = 1; i < elements.length; i++) {
            Set<String> currentSet = new HashSet<>(Arrays.asList(elements[i].split("/")));
            intersectionSet.retainAll(currentSet);  // Contains common elements
        }

        // Returns first element found if there is intersection
        if (!intersectionSet.isEmpty()) {
            return intersectionSet.iterator().next(); 
        }

        return "";  // No intersection
    }
    
    public void exit(){
        for (ManagedChannel ch : channels)
            ch.shutdown();
    }
}