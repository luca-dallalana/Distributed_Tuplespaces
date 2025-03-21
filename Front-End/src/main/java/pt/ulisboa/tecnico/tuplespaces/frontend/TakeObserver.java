package pt.ulisboa.tecnico.tuplespaces.frontend;

import io.grpc.stub.StreamObserver;
import pt.ulisboa.tecnico.tuplespaces.centralized.contract.TupleSpacesOuterClass.TakeResponse;

public class TakeObserver implements StreamObserver<TakeResponse> {
    
    ResponseCollector collector;

    public TakeObserver(ResponseCollector c){
        collector = c;
    }

    @Override
    public void onNext(TakeResponse resp){
        collector.addResponse(resp.getResult());
        collector.debug("Received take response: " + resp);
    }

    @Override
    public void onError(Throwable throwable) {
        System.out.println("Received error: " + throwable);
    }

    @Override
    public void onCompleted(){
        collector.debug("Take request completed");
    }

}
