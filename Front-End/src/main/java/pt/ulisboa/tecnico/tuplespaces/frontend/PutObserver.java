package pt.ulisboa.tecnico.tuplespaces.frontend;

import io.grpc.stub.StreamObserver;
import pt.ulisboa.tecnico.tuplespaces.centralized.contract.TupleSpacesOuterClass.PutResponse;

public class PutObserver implements StreamObserver<PutResponse>{
    ResponseCollector collector;

    public PutObserver(ResponseCollector col){
        collector = col;
    }

    @Override
    public void onNext(PutResponse resp){
        collector.addEmptyResponse();
        System.out.println("Received put response");
    }

    @Override
    public void onCompleted(){
        System.out.println("Put request completed");
    }

    @Override
    public void onError(Throwable throwable) {
        System.out.println("Received error: " + throwable);
    }

}