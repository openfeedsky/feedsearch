package com.feedsky.search.ensearch;


import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.analysis.standard.StandardAnalyzer;
import org.apache.lucene.document.Field.Index;
import org.apache.lucene.document.Field.Store;

import com.feedsky.search.ensearch.engine.AParameter;
import com.feedsky.search.ensearch.engine.SearchException;
import com.feedsky.search.util.Configuration;
import com.feedsky.search.util.Globals;

/**
 * 索引参数
 * 作者:罗文勇
 */
public class WhoisParameter extends AParameter
{
  public WhoisParameter(Class objBean)
    throws SearchException
  {
    super(objBean);
  }

  /**
   * 返回索引的路径
   */
  public String getIndexerFile()
  {
    return Configuration.getValue(Globals.INDEXER_DIR);
  }

  /**
   * 取得分析器
   */
  public Analyzer getAnalyzer()
  {
    return new StandardAnalyzer();
  }

  /**
   * 得到索引选项
   */
  public Index[] getIndexs()
  {
    return new Index[] {Index.UN_TOKENIZED,
      Index.TOKENIZED,
      Index.UN_TOKENIZED,
      Index.UN_TOKENIZED,
      Index.UN_TOKENIZED,
      Index.UN_TOKENIZED,
      Index.UN_TOKENIZED,
      Index.UN_TOKENIZED,
      Index.UN_TOKENIZED};
  }

  /**
   * 得到存储选项
   */
  public Store[] getStores()
  {
    return new Store[]{Store.YES,
      Store.YES,
      Store.YES,
      Store.YES,
      Store.YES,
      Store.YES,
      Store.YES,
      Store.YES,
      Store.COMPRESS};
  }

  /**
   * 取得字段名列表
   */
  public String[] getFieldNames()
  {
    return new String[]
      {"website_id",
      "domainname",
      "length",
      "alexa",
      "deletedate",
      "regdate",
      "expirydate",
      "whoisserver",
      "content"};
    }

    /**
     * 主键字段名称
     */
    public String getPrimaryKeyFieldName()
    {
      return "website_id";
    }
}
