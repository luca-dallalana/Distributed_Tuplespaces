package pt.ulisboa.tecnico.tuplespaces.server.domain;

import java.util.ArrayList;
import java.util.List;

public class ServerState {

  private List<String> tuples;

  public ServerState() {
    this.tuples = new ArrayList<String>();

  }

  public void put(String tuple) {
    tuples.add(tuple);
  }

  private String getMatchingTuple(String pattern) {
    for (String tuple : this.tuples) {
      if (tuple.matches(pattern)) {
        return tuple;
      }
    }
    return null;
  }

  public String read(String pattern) {
    return getMatchingTuple(pattern);
  }

  public synchronized String take(String pattern) {

    String matchingTuple = getMatchingTuple(pattern);

    while(matchingTuple == null){

      try {
        // The client waits until there is a matching tuple
        wait();

      } catch (InterruptedException e) {
        throw new RuntimeException(e);
      }

      matchingTuple = getMatchingTuple(pattern);
    }

    tuples.remove(matchingTuple);

    return matchingTuple;
  }

  public List<String> getTupleSpacesState() {
    
    return new ArrayList<>(this.tuples);
  }
}
