package com.feedsky.search.ensearch.engine;


public class SearchException  extends Exception
{
    public SearchException(String strMsg)
    {
      super(strMsg);
    }

    public SearchException (Throwable t)
    {
      super(t);
    }

    public SearchException (String strMsg, Throwable t)
    {
      super(strMsg, t);
  }
}
