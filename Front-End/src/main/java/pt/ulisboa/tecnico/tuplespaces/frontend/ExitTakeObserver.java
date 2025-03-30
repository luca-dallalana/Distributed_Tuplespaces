package pt.ulisboa.tecnico.tuplespaces.frontend;

import io.grpc.stub.StreamObserver;
import pt.ulisboa.tecnico.tuplespaces.centralized.contract.TupleSpacesOuterClass.exitTakeResponse;

public class ExitTakeObserver implements StreamObserver<exitTakeResponse> {
    ResponseCollector collector;

    public ExitTakeObserver(ResponseCollector c){
        collector = c;
    }

    @Override
    public void onNext(exitTakeResponse resp){
        collector.addResponse(resp.getResult());
    }

    @Override
    public void onError(Throwable throwable) {
        System.out.println("Received error: " + throwable);
    }

    @Override
    public void onCompleted(){
        System.out.println("Take exit request completed");
    }
}
