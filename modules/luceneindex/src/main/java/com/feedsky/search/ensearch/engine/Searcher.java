package com.feedsky.search.ensearch.engine;



import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.beanutils.PropertyUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.lucene.document.Document;
import org.apache.lucene.queryParser.MultiFieldQueryParser;
import org.apache.lucene.search.BooleanClause;
import org.apache.lucene.search.BooleanQuery;
import org.apache.lucene.search.Hits;
import org.apache.lucene.search.IndexSearcher;
import org.apache.lucene.search.Query;

import com.feedsky.search.util.StringUtil;


/**
 * Lucene搜索引擎查询类
 * 作者:Tony luo
 */
public final class Searcher
{
  AParameter aParameter;
  public Searcher(AParameter aParameter)
  {
    this.aParameter = aParameter;
  }

  private static Log logger = LogFactory.getLog(Searcher.class);

  /**
   * 最大的实例化IndexSearcher次数,如果超过这个数值,系统产生警告
   */
  final static int MAX_SEARCH_INSTANCE_TIME = 100;
  static int searcher_instance_time = 0;
  public IndexSearcher getSearcher() throws SearchException
  {
    try
    {
      IndexSearcher searcher = new IndexSearcher(aParameter.getIndexerFile());

      if (searcher_instance_time++ > MAX_SEARCH_INSTANCE_TIME)
        logger.warn("实例化IndexSearcher次数过多("+searcher_instance_time+")"
          +",为了提高查询性能建议减少IndexSearcher的实例化次数.");

      return searcher;
    } catch (IOException ex)
    {
      throw new SearchException("访问索引目录出错!",ex);
    }
  }

  /**
   * 搜索
   * objBean: 索引的对象
   * offset:  记录开始位置
   * rowsToReturn: 返回的记录数
   */
  public Result search(IndexSearcher objIndexSearcher, Object objBean,  int offset, int rowsToReturn)
    throws SearchException
  {
    String[][] arrFieldValues = getSearchFieldvalues(objBean);
    String[] arrFields = arrFieldValues[0];
    String[] arrValues = arrFieldValues[1];

    if (arrFields == null)
      throw new IllegalArgumentException("搜索对象没有设置值!");

    IndexSearcher objSearcher = objIndexSearcher;
    if (objSearcher == null)
      objSearcher = getSearcher();

    Hits objHits = null;
    Result objResult = new Result();
    try
    {
      BooleanQuery objQuery = new BooleanQuery();
      Query keyQuery = MultiFieldQueryParser.parse(arrValues, arrFields, aParameter.getAnalyzer());
      objQuery.add(keyQuery, BooleanClause.Occur.MUST);

      objHits = objSearcher.search(objQuery);

      objResult.setRows(objHits.length());
      objResult.setResultList(getResultList(objHits,objBean,offset,rowsToReturn,objResult.getRows()));

    } catch (Exception ex)
    {
      throw new SearchException("搜索出错!",ex);
    } finally
    {
      if (objIndexSearcher == null)
        closeSearcher(objSearcher);
    }

    return objResult;
  }

  /**
   * 关闭IndexSearcher
   */
  public void closeSearcher(IndexSearcher objSearcher) throws SearchException
  {
    try
    {
      objSearcher.close();
    } catch (Exception ex)
    {
      throw new SearchException("关闭IndexReader出现异常!",ex);
    }
  }

  /**
   * 得到搜索的字段名称
   */
  String[][] getSearchFieldvalues(Object objBean) throws SearchException
  {
    List<String> fieldsList = new ArrayList<String>();
    List<String> valuesList = new ArrayList<String>();
    java.lang.reflect.Field[] arrFields = objBean.getClass().getDeclaredFields();
    try
    {
      for (int i = 0; i < arrFields.length; i++)
      {
        String strFieldValue = (String) PropertyUtils.getProperty(objBean, arrFields[i].getName());
        if (!StringUtil.isBlackNull(strFieldValue))
        {
          fieldsList.add(arrFields[i].getName());
          valuesList.add(strFieldValue);
        }
      }
      if (StringUtil.isListNull(fieldsList))
        return null;

      String[][] result = new String[2][fieldsList.size()];
      result[0] = (String[])fieldsList.toArray(new String[fieldsList.size()]);
      result[1] = (String[])valuesList.toArray(new String[fieldsList.size()]);

      return result;
    } catch (Exception ex)
    {
      throw new SearchException(ex);
    }
  }


  /**
   * 得到结果
   */
  List getResultList(Hits objHits, Object objBean, int offset, int rowsToReturn, int totals) throws SearchException
  {
    if (totals < offset || offset<0)
      throw new IllegalArgumentException("偏移量不对! totals ["+totals+"] offset ["+offset+"]");

    List resultList = new ArrayList();
    try
    {
      int endCount = Math.min(offset + rowsToReturn, totals);
      for (int i = offset; i < endCount; i++)
      {
        Document objDocument = objHits.doc(i);
        java.lang.reflect.Field[] arrFields = objBean.getClass().getDeclaredFields();
        Object newObject = objBean.getClass().newInstance();

        for (int j = 0; j < arrFields.length; j++)
        {
          String strValue = objDocument.get(arrFields[j].getName());
          PropertyUtils.setProperty(newObject,arrFields[j].getName(),strValue);
        }
        resultList.add(newObject);
      }

    } catch (Exception ex)
    {
      throw new SearchException(ex);
    }
    return resultList;
  }
}
