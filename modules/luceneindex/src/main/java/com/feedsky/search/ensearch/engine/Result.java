package com.feedsky.search.ensearch.engine;

import java.util.List;

/**
 * 包括查询结果和记录总数
 */
public class Result
{
  //记录总数
  private int rows;
  //查询结果
  private List resultList;

  public int getRows()
  {
    return rows;
  }

  public void setRows(int rows)
  {
    this.rows = rows;
  }

  public List getResultList()
  {
    return resultList;
  }

  public void setResultList(List resultList)
  {
    this.resultList = resultList;
  }
}
