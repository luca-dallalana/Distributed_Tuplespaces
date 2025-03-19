package pt.ulisboa.tecnico;

import io.grpc.stub.StreamObserver;
import pt.ulisboa.tecnico.tuplespaces.centralized.contract.TupleSpacesOuterClass.TakeResponse;
import pt.ulisboa.tecnico.tuplespaces.frontend.ResponseCollector;

public class TakeObserver implements StreamObserver<TakeResponse> {
    
    ResponseCollector collector;

    public TakeObserver(ResponseCollector c){
        collector = c;
    }

    @Override
    public void onNext(TakeResponse resp){
        collector.addResponse(resp.getResult());
        System.out.println("Received take response: " + resp);
    }

    @Override
    public void onError(Throwable throwable) {
        System.out.println("Received error: " + throwable);
    }

    @Override
    public void onCompleted(){
        System.out.println("Take request completed");
    }

}
