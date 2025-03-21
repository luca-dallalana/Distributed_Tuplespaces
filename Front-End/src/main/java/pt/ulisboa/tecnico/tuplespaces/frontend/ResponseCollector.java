package pt.ulisboa.tecnico.tuplespaces.frontend;

import java.util.ArrayList;

public class ResponseCollector{
    ArrayList<String> collectedResponses;
    private int totalResponses = 0;
    private static final boolean DEBUG_FLAG = (System.getProperty("debug") != null);

    // Enables debug messages when using -Ddebug flag
    public void debug(String debugMessage) {
		if (DEBUG_FLAG)
			System.err.println(debugMessage);
	}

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