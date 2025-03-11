package pt.ulisboa.tecnico.tuplespaces.frontend;

import java.util.ArrayList;

public class ResponseCollector{
    ArrayList<String> collectedResponses;

    public ResponseCollector() {
        collectedResponses = new ArrayList<String>();
    }

    public void addResponse(String response){
        collectedResponses.add(response);
        synchronized (this) {
            notifyAll();
        }
    }

    public void waitUntilReceived(int numResponses) throws InterruptedException{

        while(collectedResponses.size() < numResponses){
            synchronized (this) {
                wait();
            }
        }
    }

    public String getResponses(){
        String res = new String();
        synchronized (this) {
            
            for (String s : collectedResponses) {
                res = res.concat(s);
            }
            
        }
        return res;
    }
}