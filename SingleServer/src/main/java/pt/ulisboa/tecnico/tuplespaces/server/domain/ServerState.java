package pt.ulisboa.tecnico.tuplespaces.server.domain;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ServerState {

  private List<String> tuples;
  private Map<String,Boolean> votedTuples;

  
  private static final boolean DEBUG_FLAG = (System.getProperty("debug") != null);

  // Enables debug messages when using -Ddebug flag
  public void debug(String debugMessage) {
		if (DEBUG_FLAG)
			System.err.println(debugMessage);
	}

  public ServerState() {
    this.tuples = new ArrayList<String>();
    this.votedTuples = new HashMap<>();
  }

  public void put(String tuple) {

    debug("Putting tuple:" + tuple);
    tuples.add(tuple);
    debug("Notifying all clients of a new inserted tuple:" + tuple);

    votedTuples.put(tuple, false);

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

  public String read(String pattern) {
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
    return matchingTuple;
  }

  // take exit
  public String take(String pattern) {
    String matchingTuple;
        
    matchingTuple = getMatchingTuple(pattern);

    synchronized (this) {  
      tuples.remove(matchingTuple);
      notifyAll();
    }
    
    debug(String.format("Removed %s from tuples list", matchingTuple));
    return matchingTuple;
  }

  public List<String> getTupleSpacesState() {
    synchronized (this) { 
      return this.tuples;
    }
  }

  public boolean enterTake(String searchPattern){
    while ((votedTuples.get(searchPattern) == null) || (votedTuples.get(searchPattern) == true)) {

      // tuple doesn't exist or replica already voted
      try {
          synchronized (this) { 
            System.out.println("waiting to vote for tuple:" + searchPattern);
            wait();
          }

      } catch (InterruptedException e) {
        throw new RuntimeException(e);
      }        
    }

    votedTuples.replace(searchPattern, true);
    return votedTuples.get(searchPattern);
  }

}
