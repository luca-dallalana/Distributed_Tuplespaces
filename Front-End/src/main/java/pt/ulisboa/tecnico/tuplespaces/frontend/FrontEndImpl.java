package pt.ulisboa.tecnico.tuplespaces.frontend;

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
    private final TupleSpacesGrpc.TupleSpacesBlockingStub stub;
    private final ManagedChannel channel;

    private static final boolean DEBUG_FLAG = (System.getProperty("debug") != null);

    // Enables debug messages when using -Ddebug flag
    public void debug(String debugMessage) {
		if (DEBUG_FLAG)
			System.err.println(debugMessage);
	}

    public FrontEndImpl(String host){
        channel = ManagedChannelBuilder.forTarget(host).usePlaintext().build();
        debug("Created channel ");
        this.stub = TupleSpacesGrpc.newBlockingStub(channel);
        debug("Created blocking stub");

    }

    @Override
    public void put(PutRequest request, StreamObserver<PutResponse> responseObserver){
        PutResponse response = stub.put(request);
        responseObserver.onNext(response);
        debug("Sending put response to client");
        responseObserver.onCompleted();
        debug("Put operation completed");
    }

    @Override
    public void read(ReadRequest request, StreamObserver<ReadResponse> responseObserver){
        ReadResponse response = stub.read(request);
        responseObserver.onNext(response);
        debug("Sending read response to client");
        responseObserver.onCompleted();
        debug("Read operation completed");
    }

    @Override
    public void take(TakeRequest request, StreamObserver<TakeResponse> responseObserver){
        TakeResponse response = stub.take(request);
        responseObserver.onNext(response);
        debug("Sending take response to client");
        responseObserver.onCompleted();
        debug("Take operation completed");
    }

    @Override
    public void getTupleSpacesState(getTupleSpacesStateRequest request, StreamObserver<getTupleSpacesStateResponse> responseObserver){
        getTupleSpacesStateResponse response = stub.getTupleSpacesState(request);
        responseObserver.onNext(response);
        debug("Sending tuples state response to client");
        responseObserver.onCompleted();
        debug("Get tuple spaces state operation completed");
    }

    public void exit(){
        debug("Sutting down channel");
        channel.shutdown();
    }
}