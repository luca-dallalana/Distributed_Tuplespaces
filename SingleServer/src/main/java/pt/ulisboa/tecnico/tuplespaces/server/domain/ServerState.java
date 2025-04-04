package pt.ulisboa.tecnico.tuplespaces.server.domain;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ServerState {

  private List<String> tuples;
  // key -> object id
  // value -> client id of the client that made the take request
  private Map<Integer,Integer> votedTuples;
  private Map<Integer,Integer> requestOrder;

  
  private static final boolean DEBUG_FLAG = (System.getProperty("debug") != null);

  // Enables debug messages when using -Ddebug flag
  public void debug(String debugMessage) {
		if (DEBUG_FLAG)
			System.err.println(debugMessage);
	}

  public void verifyLinearization(int clientId, int requestId){
    debug("clientId: " + clientId);
    debug("requestId: " + requestId);
    // checks if the client already made a request
    if(!requestOrder.containsKey(clientId)){
      requestOrder.put(clientId,0);
    }

    // waits until previous request from the same client finishes
    while (requestOrder.get(clientId) != requestId - 1) {
      try {
        synchronized (this) {   
          wait();
        }

      } catch (InterruptedException e) {
        throw new RuntimeException(e);
      }   
    }
  }

  public ServerState() {
    this.tuples = new ArrayList<String>();
    this.votedTuples = new HashMap<>();
    this.requestOrder = new HashMap<>();
  }

  public void put(String tuple, int clientId, int requestId) {
    
    verifyLinearization(clientId, requestId);

    debug("Putting tuple:" + tuple);
    tuples.add(tuple);
    debug("Notifying all clients of a new inserted tuple:" + tuple);

    // Gets object id for this tuple
    int objectId = tuple.hashCode();
    // Adds tuple to the hashmap for take operation
    votedTuples.put(objectId, -1);

    // Increments the requestOrder counter 
    requestOrder.put(clientId,requestId);
    debug("Incremented request order");
    synchronized (this) {
      notifyAll();
    }
  }

  private String getMatchingTuple(String pattern) {
    for (String tuple : this.tuples) {
      
      synchronized (this) { 
        if (tuple.matches(pattern)) {
          debug("Found matching tuple:" + tuple);
          return tuple;
        }
      }
    }
    return null;
  }

  public String read(String pattern, int clientId, int requestId) {

    verifyLinearization(clientId, requestId);
    String matchingTuple;

    matchingTuple = getMatchingTuple(pattern);

    while(matchingTuple == null){

      try {
        // The client waits until there is a matching tuple
        debug("Waiting for matching tuple");
        synchronized (this) {   
          wait();
        }

      } catch (InterruptedException e) {
        throw new RuntimeException(e);
      }

      matchingTuple = getMatchingTuple(pattern);
    
    }

    debug(String.format("Found matching tuple:" + matchingTuple));
    // Increments the requestOrder counter 
    requestOrder.put(clientId,requestId);
    debug("Incremented request order");
    synchronized (this) {
      notifyAll();
    }
    return matchingTuple;
  }

  // take exit
  public String exitTake(String tuple, int clientId, int requestId) {
    synchronized (this) {

      if(!tuple.isEmpty()){
        // waits for tuple to exist in replica outside voter set
        while (!tuples.contains(tuple)) {
          try {         
            wait();
          } catch (InterruptedException e) {
            throw new RuntimeException(e);
          }
        }
        int objectId = tuple.hashCode();
        // removes tuple from list and hashmap
        tuples.remove(tuple);
        votedTuples.remove(objectId);

      }
      // releases all tuples that were locked for the request
      votedTuples.forEach((key, value) -> {
        if(value.equals(clientId)){
          debug("released: " + key);
          votedTuples.put(key, -1);
        }
      });
    }
    // Increments the requestOrder counter 
    requestOrder.put(clientId,requestId);
    debug("Incremented request order");
    synchronized (this) {
      notifyAll();
    }
    return tuple;
  }

  public List<String> getTupleSpacesState(int clientId, int requestId) {

    verifyLinearization(clientId, requestId);
    requestOrder.put(clientId,requestId);
    synchronized (this) { 
      notifyAll();
      return this.tuples;
    }
  }

  public String enterTake(String searchPattern, int clientId, int requestId){

    verifyLinearization(clientId, requestId);

    int nMatches = 0;
    String allMatches = new String();
    while (true) {
      for (String tuple : this.tuples){
        synchronized (this) { 
          // checks if tuple matches pattern
          if (tuple.matches(searchPattern)) {
            nMatches++;
            debug("Found matching tuple:" + tuple);
            int objectID = tuple.hashCode();
            // checks if tuple isn't locked
            int currentVoted = votedTuples.get(objectID);
            debug(String.format("currentVoted: %d tuple: %s",currentVoted,tuple ));
            if(votedTuples.get(objectID) == -1){

              // locks the matching tuple
              votedTuples.put(objectID, clientId);
              debug(String.format("locked for: %d tuple: %s",votedTuples.get(objectID),tuple ));
          
              // adds matching tuple to response
              allMatches = allMatches.concat(tuple);
            }
          }
        }
      }
      if(nMatches == 0){
        try {  
          debug("Waiting in enter take");    
          synchronized(this){  
            wait();
          }
        } catch (InterruptedException e) {
          throw new RuntimeException(e);
        }
      } else{break;}
    }
    // adds / to distinguish matching tuples from other replicas
    allMatches = allMatches.concat("/");
    return allMatches;
  }

}
