package pt.ulisboa.tecnico.tuplespaces.frontend;

import io.grpc.stub.StreamObserver;
import pt.ulisboa.tecnico.tuplespaces.centralized.contract.TupleSpacesOuterClass.enterTakeResponse;

public class EnterTakeObserver implements StreamObserver<enterTakeResponse> {
    
    ResponseCollector collector;

    public EnterTakeObserver(ResponseCollector c){
        collector = c;
    }

    @Override
    public void onNext(enterTakeResponse resp){
        if(resp.getGranted() == true){
            collector.addEmptyResponse();
            System.out.println("Received lock granted response");
        }
    }

    @Override
    public void onError(Throwable throwable) {
        System.out.println("Received error: " + throwable);
    }

    @Override
    public void onCompleted(){
        System.out.println("Lock request completed");
    }

}
