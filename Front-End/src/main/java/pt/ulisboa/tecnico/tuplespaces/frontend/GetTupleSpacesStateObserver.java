package pt.ulisboa.tecnico.tuplespaces.frontend;

import java.util.ArrayList;
import java.util.List;

import io.grpc.stub.StreamObserver;
import pt.ulisboa.tecnico.tuplespaces.centralized.contract.TupleSpacesOuterClass.getTupleSpacesStateRequest;
import pt.ulisboa.tecnico.tuplespaces.centralized.contract.TupleSpacesOuterClass.getTupleSpacesStateResponse;

public class GetTupleSpacesStateObserver implements StreamObserver<getTupleSpacesStateResponse> {

    ResponseCollector collector;

    public GetTupleSpacesStateObserver(ResponseCollector c){
        collector = c;
    }

    @Override
    public void onNext(getTupleSpacesStateResponse getStateResponse){
        String response = new String(); 
        List<String> tuples = new ArrayList<>(getStateResponse.getTupleList());
        for(String s: tuples){
            response = response.concat(s);
        }
        collector.addResponse(response);
        System.out.println("Current state: " + getStateResponse);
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