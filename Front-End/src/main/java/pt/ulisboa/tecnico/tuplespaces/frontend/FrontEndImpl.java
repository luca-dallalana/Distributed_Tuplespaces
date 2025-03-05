package pt.ulisboa.tecnico.tuplespaces.frontend;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.stub.StreamObserver;

import pt.ulisboa.tecnico.tuplespaces.centralized.contract.TupleSpacesGrpc;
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

    public FrontEndImpl(String host){
        channel = ManagedChannelBuilder.forTarget(host).usePlaintext().build();
        this.stub = TupleSpacesGrpc.newBlockingStub(channel);

    }

    public void put(PutRequest request, StreamObserver<PutResponse> responseObserver){
        PutResponse response = stub.put(request);
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    public void read(ReadRequest request, StreamObserver<ReadResponse> responseObserver){
        ReadResponse response = stub.read(request);
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    public void take(TakeRequest request, StreamObserver<TakeResponse> responseObserver){
        TakeResponse response = stub.take(request);
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    public void getTupleSpacesState(getTupleSpacesStateRequest request, StreamObserver<getTupleSpacesStateResponse> responseObserver){
        getTupleSpacesStateResponse response = stub.getTupleSpacesState(request);
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    public void close(){
        channel.shutdown();
    }
}