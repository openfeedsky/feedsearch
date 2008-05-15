package com.feedsky.search.ensearch.engine;


import org.apache.commons.beanutils.PropertyUtils;
import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.analysis.standard.StandardAnalyzer;
import org.apache.lucene.document.Field;

import com.feedsky.search.ensearch.utility.jlang.StringUtility;

/**
 * 参数说明文件抽象类
 * 作者: Tony luo
 */
public abstract class AParameter
{
  Object thisObject = null;
  public AParameter(Class objBean) throws SearchException
  {
    try
    {
      thisObject = objBean.newInstance();
    } catch (Exception ex)
    {
      throw new SearchException("初始化对象出错!",ex);
    }

    if (!(thisObject instanceof Searchable))
    {
      throw new SearchException("此对象不能索引!");
    }
  }

  /**
   * 得到索引文件路径
   */
  public abstract String getIndexerFile();

  /**
   * 控制一个segment中可以保存的最大document数目，值较小有利于追加索引的速度 Integer.MAX_VALUE
   */
  public int getMaxMergeDocs()
  {
    return Integer.MAX_VALUE;
  }

  /**
   * 控制写入一个新的segment前内存中保存的document的数目，设置较大的数目可以加快建索引速度，默认为10
   */
  public int getMaxBufferedDocs()
  {
    return 10;
  }

  /**
   * 控制多个segment合并的频率，值较大时建立索引速度较快，默认是10，可以在建立索引时设置为100
   */
  public int getMergeFactor()
  {
    return 100;
  }

  /**
   * 是否采用复合文件
   */
  public boolean getUseCompoundFile()
  {
    return true;
  }

  /**
   * 取得分析器
   */
  public Analyzer getAnalyzer()
  {
    return new StandardAnalyzer();
  }


  /**
   * 取得主键字段名,在更新和删除索引的时候需要一个主键
   */
  public abstract String getPrimaryKeyFieldName();


  /**
   * 取得主键值
   */
  public final String getPrimaryKeyFieldValue(Object objBean) throws SearchException
  {
    try
    {
      String strValue = (String)PropertyUtils.getProperty(objBean,getPrimaryKeyFieldName());
      if(StringUtility.isNull(strValue))
        throw new SearchException("主键值为空.");

      return strValue;
    } catch (Exception e)
    {
      throw new SearchException(e);
    }
  }

  /**
   * 取得要索引的字段名字
   */
  public abstract String[] getFieldNames();

  /**
   * 取得Store项
   */
  public abstract Field.Store[] getStores();

  /**
   * 取得Index项
   */
  public abstract Field.Index[] getIndexs();

  /**
   * 检查各项参数是否正确
   */
  void check() throws SearchException
  {
    String[] arrFieldName = getFieldNames();
    Field.Store[] arrStores = getStores();
    Field.Index[] arrIndexs = getIndexs();
    if (arrFieldName == null || arrStores == null || arrIndexs == null
      || arrStores.length != arrIndexs.length
      || arrFieldName.length != arrIndexs.length)
    {
      throw new IllegalArgumentException("列名、Store项或Index项数组不正确!");
    }

    try
    {
      for (int i = 0; i < getFieldNames().length; i++)
      {
        PropertyUtils.getProperty(thisObject,getFieldNames()[i]);
      }
    } catch (Exception ex)
    {
      throw new SearchException("设置的字段与实际不符");
    }

  }
}
