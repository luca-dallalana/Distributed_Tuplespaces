package pt.ulisboa.tecnico.tuplespaces.server.domain;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ServerState {

  private List<String> tuples;
  private Map<String,List<Boolean>> votedTuples;

  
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

    // If the tuple is not on the hashmap adds tuple and creates a list for the voted boolean
    votedTuples.putIfAbsent(tuple, new ArrayList<>());
    // Sets voted as false 
    votedTuples.get(tuple).add(false);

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

    // access to critical section was granted, so the tuple is removed from the list
    synchronized (this) {  
      tuples.remove(matchingTuple);
      debug(String.format("Removed %s from tuples list", matchingTuple));
      if (votedTuples.get(matchingTuple).size() == 1) {
        votedTuples.remove(matchingTuple);
      } else{
        votedTuples.get(matchingTuple).remove(0);
        debug("Released vote for: " + matchingTuple);
      }
      notifyAll();
    }
    
    return matchingTuple;
  }

  public List<String> getTupleSpacesState() {
    synchronized (this) { 
      return this.tuples;
    }
  }

  public boolean enterTake(String searchPattern){
    boolean granted = false;
    
    while (true) { 
    
          
      List<Boolean> voteList = votedTuples.get(searchPattern);
      // checks if tuple exists
      if(voteList != null){
        
        // checks if already voted for specific tuple 
        // also handles duplicates, so that multiple take requests can happen at the same time
        for(int i = 0; i < voteList.size(); i++){
          if(!voteList.get(i)){  
            voteList.set(i, true);
            debug("Voted for tuple: " + searchPattern);
            granted = true;
            debug("Granted access to critical section");
            break;
          }
        }
      }


      if(granted){
        break;
      } else {
        // waits for tuple to be added to the list or the vote to be released
        try {
          synchronized (this) {   
            wait();
          }
    
        } catch (InterruptedException e) {
          throw new RuntimeException(e);
        }
      }
      
    }
    return true;
  }

}
