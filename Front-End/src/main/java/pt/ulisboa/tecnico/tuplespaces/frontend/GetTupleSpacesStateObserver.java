package pt.ulisboa.tecnico.tuplespaces.frontend;

import io.grpc.stub.StreamObserver;
import pt.ulisboa.tecnico.tuplespaces.centralized.contract.TupleSpacesOuterClass.getTupleSpacesStateRequest;
import pt.ulisboa.tecnico.tuplespaces.centralized.contract.TupleSpacesOuterClass.getTupleSpacesStateResponse;

public class GetTupleSpacesStateObserver implements StreamObserver<getTupleSpacesStateResponse> {

    ResponseCollector collector;

    public GetTupleSpacesStateObserver(ResponseCollector c){
        collector = c;
    }

    @Override
    public void onNext(getTupleSpacesStateResponse getResponse){
        collector.addResponse(getResponse.getTupleList());
        System.out.println("Current state: " + getResponse);
    }

    @Override
    public void onError(Throwable throwable) {
        System.out.println("Received error: " + throwable);
    }

    @Override
    public void onCompleted() {
        System.out.println("Request completed");
    }
}