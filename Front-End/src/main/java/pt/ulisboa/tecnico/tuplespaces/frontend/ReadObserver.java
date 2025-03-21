package pt.ulisboa.tecnico.tuplespaces.frontend;

import io.grpc.stub.StreamObserver;
import pt.ulisboa.tecnico.tuplespaces.centralized.contract.TupleSpacesOuterClass.ReadResponse;

public class ReadObserver implements StreamObserver<ReadResponse> {

    ResponseCollector collector;

    public ReadObserver (ResponseCollector c) {
        collector = c;
    }

    @Override
    public void onNext(ReadResponse r) {
        collector.addResponse(r.getResult());
        collector.debug("Received read response: " + r);
    
    }

    @Override
    public void onError(Throwable throwable) {
        System.out.println("Received error: " + throwable);
    }

    @Override
    public void onCompleted() {
        collector.debug("Read request completed");
    }
}