package pt.ulisboa.tecnico.tuplespaces.server;

import java.util.List;

import io.grpc.stub.StreamObserver;
import pt.ulisboa.tecnico.tuplespaces.centralized.contract.TupleSpacesGrpc;
import pt.ulisboa.tecnico.tuplespaces.centralized.contract.TupleSpacesOuterClass.PutRequest;
import pt.ulisboa.tecnico.tuplespaces.centralized.contract.TupleSpacesOuterClass.PutResponse;
import pt.ulisboa.tecnico.tuplespaces.centralized.contract.TupleSpacesOuterClass.ReadRequest;
import pt.ulisboa.tecnico.tuplespaces.centralized.contract.TupleSpacesOuterClass.ReadResponse;
import pt.ulisboa.tecnico.tuplespaces.centralized.contract.TupleSpacesOuterClass.enterTakeRequest;
import pt.ulisboa.tecnico.tuplespaces.centralized.contract.TupleSpacesOuterClass.enterTakeResponse;
import pt.ulisboa.tecnico.tuplespaces.centralized.contract.TupleSpacesOuterClass.exitTakeRequest;
import pt.ulisboa.tecnico.tuplespaces.centralized.contract.TupleSpacesOuterClass.exitTakeResponse;
import pt.ulisboa.tecnico.tuplespaces.centralized.contract.TupleSpacesOuterClass.getTupleSpacesStateRequest;
import pt.ulisboa.tecnico.tuplespaces.centralized.contract.TupleSpacesOuterClass.getTupleSpacesStateResponse;
import pt.ulisboa.tecnico.tuplespaces.server.domain.ServerState;


public class ServerImpl extends TupleSpacesGrpc.TupleSpacesImplBase{
    
    private ServerState serverState = new ServerState();

    @Override
    public void put(PutRequest request, StreamObserver<PutResponse> responseObserver){
        String delay = HeaderServerInterceptor.DELAY_CONTEXT_KEY.get();
        if((delay != null)){
            int delayValue = Integer.parseInt(delay);
            if (delayValue > 0) {
                try {
                    serverState.debug("Applying delay of " + delayValue + " ms");
                    Thread.sleep(delayValue*1000);
                }catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }
        String newTuple = request.getNewTuple();
        int clientId = request.getClientId();
        int requestId = request.getRequestId();
        serverState.debug("New tuple from PutRequest:" + newTuple);

        // Call the put method from serverState
        serverState.put(newTuple,clientId,requestId);

        // Create the response
        // Used getDefaultInstance because the response doesn't have parameters
        PutResponse response = PutResponse.getDefaultInstance();
        
        // Send the response
        responseObserver.onNext(response);
        serverState.debug("Sending the put response to the client");

        // Notify the client that the put operation is complete
        responseObserver.onCompleted();
        serverState.debug("Put operation complete");

    }

    @Override
    public void read(ReadRequest request, StreamObserver<ReadResponse> responseObserver){
        String delay = HeaderServerInterceptor.DELAY_CONTEXT_KEY.get();
        if((delay != null)){
            int delayValue = Integer.parseInt(delay);
            if (delayValue > 0) {
                try {
                    serverState.debug("Applying delay of " + delayValue + " ms");
                    Thread.sleep(delayValue*1000);
                }catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }
        String searchPattern = request.getSearchPattern();
        int clientId = request.getClientId();
        int requestId = request.getRequestId();
        serverState.debug("Search pattern from ReadRequest:" + searchPattern);

        String result = serverState.read(searchPattern,clientId,requestId);

        ReadResponse response = ReadResponse.newBuilder().setResult(result).build();

        responseObserver.onNext(response);
        serverState.debug("Sending the read response to the client");

        responseObserver.onCompleted();
        serverState.debug("Read operation complete");
    }

    @Override
    public void exitTake(exitTakeRequest request, StreamObserver<exitTakeResponse> responseObserver){
        String delay = HeaderServerInterceptor.DELAY_CONTEXT_KEY.get();
        if((delay != null)){
            int delayValue = Integer.parseInt(delay);
            if (delayValue > 0) {
                try {
                    serverState.debug("Applying delay of " + delayValue + " ms");
                    Thread.sleep(delayValue*1000);
                }catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }
        String searchPattern = request.getSearchPattern();
        int clientId = request.getClientId();
        int requestId = request.getRequestId();
        serverState.debug("Search pattern from TakeRequest:" + searchPattern);

        String result = serverState.exitTake(searchPattern,clientId,requestId);

        exitTakeResponse response = exitTakeResponse.newBuilder().setResult(result).build();

        responseObserver.onNext(response);
        serverState.debug("Sending the take response to the client");

        responseObserver.onCompleted();
        serverState.debug("Take operation complete");
    }

    @Override
    public void getTupleSpacesState(getTupleSpacesStateRequest request, StreamObserver<getTupleSpacesStateResponse> responseObserver){

        serverState.debug("Getting the tuple list in the server");
        int clientId = request.getClientId();
        int requestId = request.getRequestId();
        List<String> result = serverState.getTupleSpacesState(clientId,requestId);
        
        // addAllTuple adds all the elements of the result list to response        
        getTupleSpacesStateResponse response = getTupleSpacesStateResponse.newBuilder().addAllTuple(result).build();

        responseObserver.onNext(response);
        serverState.debug("Sending the state response to the client");

        responseObserver.onCompleted();
        serverState.debug("TupleSpaces state operation complete");
    }


    @Override
    public void enterTake(enterTakeRequest request, StreamObserver<enterTakeResponse> responObserver){
        String searchPattern = request.getSearchPattern();
        int clientId = request.getClientId();
        int requestId = request.getRequestId();
        serverState.debug("Trying to enterTake with: " + searchPattern);
        String result = serverState.enterTake(searchPattern,clientId, requestId);

        enterTakeResponse response = enterTakeResponse.newBuilder().setMatch(result).build();

        responObserver.onNext(response);
        serverState.debug("Sending the enterTake response to the client");
        responObserver.onCompleted();
    }
}