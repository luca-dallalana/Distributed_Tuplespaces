package pt.ulisboa.tecnico.tuplespaces.frontend;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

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

    private Map<Integer,List<Integer>> requestOrder;

    // Enables debug messages when using -Ddebug flag
    public void debug(String debugMessage) {
		if (DEBUG_FLAG)
			System.err.println(debugMessage);
	}

    public void createRequestId(int clientId){
        // checks if the client already made a request, increments request counter and sets take flag to 0
        if(!requestOrder.containsKey(clientId)){
            requestOrder.put(clientId,new ArrayList<>(Arrays.asList(1,0)));
        } 
        else {
            requestOrder.put(clientId, new ArrayList<>(Arrays.asList(requestOrder.get(clientId).get(0) + 1,
            requestOrder.get(clientId).get(1))));
        }
    }

    public FrontEndImpl(ArrayList<String> host, int port){
        this.requestOrder = new HashMap<>();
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

        int clientId = request.getClientId();
        createRequestId(clientId);
        int requestId = requestOrder.get(clientId).get(0);
        // Waits until the last take from this client finishes
        while(requestOrder.get(clientId).get(1) != 0){
            debug("Waiting for take to finish");
            try {
                synchronized(this){
                    wait();
                }
            } catch (InterruptedException e) {
                responseObserver.onError(e);
            }
        }
        String tuple = request.getNewTuple();

        PutRequest putReq = PutRequest.newBuilder().setClientId(clientId).setRequestId(requestId).setNewTuple(tuple).build();

        for(int i = 0; i < numServers; i++){
            if (splitDelay.length == 3) {
                getStubWithDelay(splitDelay[i], i).put(putReq,new PutObserver(collector)); 
            } else{
                getStubWithDelay("", i).put(putReq,new PutObserver(collector));
            }
        } 

        // minimize latency: return to the client without waiting for responses from the replicas
        responseObserver.onNext(PutResponse.getDefaultInstance());
        
        try {
            collector.waitUntilReceived(numServers);
        } catch (InterruptedException e) {
            responseObserver.onError(e);
        }
        String response = collector.getResponses();
        debug("Put response: " + response);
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

        int clientId = request.getClientId();
        createRequestId(clientId);
        int requestId = requestOrder.get(clientId).get(0);
        String searchPattern = request.getSearchPattern();

        ReadRequest readReq = ReadRequest.newBuilder().setClientId(clientId).setRequestId(requestId).setSearchPattern(searchPattern).build();
        for(int i = 0; i < numServers; i++){
            if (splitDelay.length == 3) {
                getStubWithDelay(splitDelay[i], i).read(readReq,new ReadObserver(collector)); 
            } else{
                getStubWithDelay("", i).read(readReq,new ReadObserver(collector));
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
        
        int clientId = request.getClientId();
        String searchPattern = request.getSearchPattern();
        
        // calculates voter set (2 replicas)
        int[] voterSet = {clientId % 3, (clientId + 1) % 3};
        int backoffTime = 100;
        requestOrder.put(clientId, new ArrayList<>(Arrays.asList(requestOrder.get(clientId).get(0),1)));
        
        while(true){
            createRequestId(clientId);
            int requestId = requestOrder.get(clientId).get(0);
            // starts take enter phase
            ResponseCollector enterTakeCollector = new ResponseCollector();
            enterTakeRequest enterTake = enterTakeRequest.newBuilder()
            .setSearchPattern(searchPattern).setClientId(clientId).setRequestId(requestId)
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
            
            String response = enterTakeCollector.getResponses();
            // finds intersection in the responses given by the 2 replicas
            String intersection = getIntersection(response);
            debug("intersection: " + intersection);

            // minimize latency: when tuple to be taken is found send response to client 
            if(!intersection.isEmpty()){
                TakeResponse takeResponse = TakeResponse.newBuilder().setResult(intersection).build();
                responseObserver.onNext(takeResponse);
                responseObserver.onCompleted();
                debug("sent tuple to client:" + intersection);
            }

            ResponseCollector takeCollector = new ResponseCollector();
            
            // starts take exit phase
            exitTakeRequest exitTake = exitTakeRequest.newBuilder().setSearchPattern(intersection)
            .setClientId(clientId).setRequestId(requestId)
            .build();
            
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
            // Sets the permission flag to 1 so that a waiting put can be executed
            requestOrder.put(clientId, new ArrayList<>(Arrays.asList(requestOrder.get(clientId).get(0),0))); 
            synchronized(this){
                notifyAll();           
            }
            // if there is no intersection waits before sending request again
            if (intersection.isEmpty()) {
                try {
                    debug("Intersection not found, applying exponential backoff: " + backoffTime + "ms");
                    Thread.sleep(backoffTime);
                    backoffTime *= 2; 
                } catch (InterruptedException e) {
                    responseObserver.onError(e);
                    return;
                }
            } 
            else {
                break;
            }
            
        }

    }

    @Override
    public void getTupleSpacesState(getTupleSpacesStateRequest request, StreamObserver<getTupleSpacesStateResponse> responseObserver){
        ResponseCollector collector = new ResponseCollector();
        debug("request: " + request);
        int clientId = request.getClientId();
        createRequestId(clientId);
        int requestId = requestOrder.get(clientId).get(0);
        getTupleSpacesStateRequest stateReq = getTupleSpacesStateRequest.newBuilder().setClientId(clientId).setRequestId(requestId).build();
        for(int i = 0; i < numServers; i++){
            stubs[i].getTupleSpacesState(stateReq, new GetTupleSpacesStateObserver(collector));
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
        // Creates an array with the responses content, / is used to separate responses from different replicas
        String[] elements = responses.split("/");
        if(elements.length == 0){
            return "";
        }
        Set<String> intersectionSet = new HashSet<>(Arrays.asList(elements[0].split("(?=<)")));

        for (int i = 1; i < elements.length; i++) {
            Set<String> currentSet = new HashSet<>(Arrays.asList(elements[i].split("(?=<)")));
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