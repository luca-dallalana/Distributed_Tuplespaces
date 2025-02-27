package pt.ulisboa.tecnico.tuplespaces.server;

import io.grpc.stub.StreamObserver;
import pt.ulisboa.tecnico.tuplespaces.centralized.contract.TupleSpacesGrpc;
import pt.ulisboa.tecnico.tuplespaces.centralized.contract.TupleSpacesOuterClass.PutRequest;
import pt.ulisboa.tecnico.tuplespaces.centralized.contract.TupleSpacesOuterClass.PutResponse;
import pt.ulisboa.tecnico.tuplespaces.centralized.contract.TupleSpacesOuterClass.ReadRequest;
import pt.ulisboa.tecnico.tuplespaces.centralized.contract.TupleSpacesOuterClass.ReadResponse;
import pt.ulisboa.tecnico.tuplespaces.server.domain.ServerState;


public class ServerImpl extends TupleSpacesGrpc.TupleSpacesImplBase{
    
    private ServerState serverState = new ServerState();

    @Override
    public void put(PutRequest request, StreamObserver<PutResponse> responseObserver){
        
        String newTuple = request.getNewTuple();

        // Call the put method from serverState
        serverState.put(newTuple);

        // Create the response
        // Used getDefaultInstance because the response doesn't have parameters
        PutResponse response = PutResponse.getDefaultInstance();
        
        // Send the response
        responseObserver.onNext(response);

        // Notify the client that the put operation is complete
        responseObserver.onCompleted();

    }

    @Override
    public void read(ReadRequest request, StreamObserver<ReadResponse> responseObserver){

        String searchPattern = request.getSearchPattern();

        String result = serverState.read(searchPattern);

        ReadResponse response = ReadResponse.newBuilder().setResult(result).build();

        responseObserver.onNext(response);

        responseObserver.onCompleted();

    }




}