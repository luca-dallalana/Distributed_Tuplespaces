package pt.ulisboa.tecnico.tuplespaces.frontend;

import java.util.ArrayList;

public class ResponseCollector{
    ArrayList<String> collectedResponses;
    private int totalResponses = 0;

    public ResponseCollector() {
        collectedResponses = new ArrayList<String>();
    }

    public void addResponse(String response){
        collectedResponses.add(response);
        totalResponses++;
        synchronized (this) {
            notifyAll();
        }
    }

    public void addEmptyResponse(){
        totalResponses++;
        synchronized (this) {
            notifyAll();
        }
    }

    public void waitUntilReceived(int numResponses) throws InterruptedException{

        while(totalResponses < numResponses){
            synchronized (this) {
                wait();
            }
        }
        System.out.println("out:" + totalResponses);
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