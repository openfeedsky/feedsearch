package com.feedsky.search.ensearch.engine;

import org.apache.lucene.index.IndexWriter;
import org.apache.commons.beanutils.PropertyUtils;
import java.io.IOException;
import org.apache.lucene.index.IndexReader;
import java.util.List;
import org.apache.lucene.index.Term;
import java.util.Iterator;
import org.apache.lucene.document.Document;
import org.apache.lucene.document.Field;
import org.apache.commons.logging.LogFactory;
import org.apache.commons.logging.Log;

import com.feedsky.search.ensearch.*;

/**
 * 搜索引擎索引类
 * 作者: Tony luo
 */
public final class Indexer
{
  /**
   * 连续执行优化的时间
   */
  private static final int OPTIMIZE_TIME = 60 * 100 * 20;

  AParameter aParameter;

  public Indexer(AParameter aParameter) throws SearchException
  {
    this.aParameter = aParameter;

    //检查各项参数是否正确
    aParameter.check();
  }

  private static long lastOptimizeTime = 0;

  final static int MAX_INSTANCE_WRITER_TIMES = 100;

  static int instance_writer_times = 0;

  private static Log logger = LogFactory.getLog(Indexer.class);

  /**
   * 取得一个新的IndexWriter
   * 注意:如果需要索引多条记录的时候建议不要每次创建多个新的InderWriter对象
   */
  public IndexWriter getIndexWriter() throws SearchException
  {
      IndexWriter objWriter = null;
      try
      {
        //如果目录下的索引文件不存在,创建新的.如果存在就在原来的基础上追加索引记录
        if (IndexReader.indexExists(aParameter.getIndexerFile()))
        {
          objWriter = new IndexWriter(aParameter.getIndexerFile(), aParameter.getAnalyzer(), false);
        }  else
        {
          objWriter = new IndexWriter(aParameter.getIndexerFile(), aParameter.getAnalyzer(), true);
        }

        //设置参数
        objWriter.setMaxMergeDocs(aParameter.getMaxMergeDocs());
        objWriter.setMaxBufferedDocs(aParameter.getMaxBufferedDocs());
        objWriter.setMergeFactor(aParameter.getMergeFactor());

        if (instance_writer_times++ > MAX_INSTANCE_WRITER_TIMES)
        {
          logger.warn("实例化IndexWriter的次数过多"+instance_writer_times+",为了"
            +"提高索引速度建议减少实例化IndexWriter的次数");
        }
      } catch (IOException ex)
      {
        throw new SearchException("取得IndexWriter时出现异常!",ex);
      }
      objWriter.setUseCompoundFile(aParameter.getUseCompoundFile());

      return objWriter;
  }

  /**
   * 将对象转换成Document
   */
  private Document transfer2Document(Object objBean) throws SearchException
  {
    Document objDocument = new Document();
    String[] arrFieldName = aParameter.getFieldNames();

    try
    {
      for (int i = 0; i < arrFieldName.length; i++)
      {
        String strFieldValue = (String)PropertyUtils.getProperty(objBean, arrFieldName[i]);
        objDocument.add(new Field(arrFieldName[i], transferField(strFieldValue),
                                  aParameter.getStores()[i],
                                  aParameter.getIndexs()[i]));
      }
    } catch (Exception allException)
    {
      throw new SearchException("对象转换到Document时出现错误!",allException);
    }
    return objDocument;
  }

  private String transferField(String strPreparedField)
  {
    if (strPreparedField == null)
      strPreparedField = "";
    return strPreparedField;
  }

  /**
   * 关闭IndexWriter
   */
  public void closeWriter(IndexWriter objWriter) throws SearchException
  {
    try
    {
      objWriter.close();
    } catch (Exception ex)
    {
      throw new SearchException("关闭IndexWriter出现异常!",ex);
    }
  }

  /**
   * 关闭IndexReader
   */
  public void closeReader(IndexReader objReader) throws SearchException
  {
    try
    {
      objReader.close();
    } catch (Exception ex)
    {
      throw new SearchException("关闭IndexReader出现异常!",ex);
    }
  }

  /**
   * 索引多条记录
   */
  public void addBatch(List objList) throws SearchException
  {
    IndexWriter objWriter = getIndexWriter();
    try
    {
      addBatch(objList, objWriter);
    } finally
    {
      closeWriter(objWriter);
    }
  }

  /**
   * 索引多条记录
   * 注意:如果传入的objIndexWriter为空,索引速度会非常慢
   */
  public void addBatch(List objList,IndexWriter objIndexWriter )
    throws SearchException
  {
    Iterator iter = objList.iterator();
    while (iter.hasNext())
    {
      add(iter.next(),objIndexWriter);
    }
  }

  private IndexWriter checkWriter(IndexWriter objIndexWriter)
    throws SearchException
  {
    IndexWriter objWriter = objIndexWriter;
    if (objIndexWriter == null)
      objWriter = getIndexWriter();
    return objWriter;
  }

  /**
   * 索引需要索引的文档
   */
  public void add(Object objBean)  throws SearchException
  {
    add(objBean,null);
  }

  /**
   * 索引需要索引的文档
   */
  public void add(Object objBean, IndexWriter objIndexWriter)
    throws SearchException
  {
    IndexWriter objWriter = checkWriter(objIndexWriter);
    try
    {
      objWriter.addDocument(transfer2Document(objBean));

      if (System.currentTimeMillis() - lastOptimizeTime > OPTIMIZE_TIME)
      {
        objWriter.optimize();
        lastOptimizeTime = System.currentTimeMillis();
      }

    } catch (IOException e)
    {
      throw new SearchException("Error writing new Article to index",e);
    } finally
    {
      if (objIndexWriter == null)
      {
        closeWriter(objWriter);
      }
    }
  }

  /**
   * 批量更新索引
   */
  public void updateBatch(List objList) throws SearchException
  {
    IndexWriter objWriter = getIndexWriter();
    try
    {
      updateBatch(objList, objWriter);
    } finally
    {
      closeWriter(objWriter);
    }
  }

  /**
   * 批量更新索引
   */
  public void updateBatch(List objList, IndexWriter objIndexWriter)
    throws SearchException
  {
    Iterator iter = objList.iterator();
    while (iter.hasNext())
    {
      add(iter.next(),objIndexWriter);
    }
  }

  /**
   * 更新索引
   */
  public void update (Object objBean) throws SearchException
  {
    update(objBean, null);
  }

  /**
   * 更新索引
   */
  public void update(Object objBean, IndexWriter objIndexWriter)
    throws SearchException
  {
    IndexWriter objWriter = checkWriter(objIndexWriter);

    Term term = new Term(aParameter.getPrimaryKeyFieldName(), aParameter.getPrimaryKeyFieldValue(objBean));

    try
    {
      objWriter.updateDocument(term, transfer2Document(objBean), aParameter.getAnalyzer());
    } catch (IOException ioException)
    {
      throw new SearchException("更新时出现异常",ioException);
    } finally
    {
        if (objIndexWriter == null)
        {
          closeWriter(objWriter);
        }
    }
  }

  private IndexReader checkReader(IndexReader objIndexReader)
    throws SearchException
  {
    IndexReader objWriter = objIndexReader;
    if (objIndexReader == null)
      objWriter = getIndexReader();
    return objWriter;
  }

  final static int MAX_INSTANCE_READER_TIMES = 100;

  static int instance_reader_times = 0;

  public IndexReader getIndexReader() throws SearchException
  {
    IndexReader objReader = null;
    try
    {
      objReader =  IndexReader.open(aParameter.getIndexerFile());
      if (objReader == null)
        throw new SearchException("IndexReader取不到目录,请确认索引目录:"+aParameter.getIndexerFile()+"是否正确");

      if (instance_reader_times++ > MAX_INSTANCE_READER_TIMES)
      {
        logger.warn("实例化IndexReader的次数过多"+instance_reader_times+",为了"
            +"提高索引速度建议减少实例化IndexReader的次数");
      }
      return objReader;

    } catch (Exception ex)
    {
      throw new SearchException(ex);
    }
  }

  /**
   * 批量删除
   */
  public void deleteBatch(List objList, IndexReader objIndexReader)
    throws SearchException
  {
    Iterator iter = objList.iterator();
    while (iter.hasNext())
    {
      delete(iter.next(),objIndexReader);
    }
  }

  /**
   * 删除索引
   */
  public int delete(Object objBean) throws SearchException
  {
    return delete(objBean,null);
  }

  /**
   * 删除索引
   */
  public int delete(Object objBean, IndexReader objIndexReader)
    throws SearchException
  {
    IndexReader objReader = checkReader(objIndexReader);
    try
    {

      Term term = new Term(aParameter.getPrimaryKeyFieldName(),
                           aParameter.getPrimaryKeyFieldValue(objBean));
      return objReader.deleteDocuments(term);

    } catch (Exception e)
    {
      throw new SearchException("删除索引失败,主键内容[ "+ aParameter.getPrimaryKeyFieldValue(objBean)+"]",e);
    } finally
    {
      if (objIndexReader == null)
      {
        closeReader(objReader);
      }
    }
  }

  /**
   * 取得记录总数
   */
  public int getNumDocs(IndexReader objIndexReader)  throws SearchException
  {
      int numDocs = -1;
      IndexReader objReader = checkReader(objIndexReader);

      try
      {
        numDocs = objReader.numDocs();
      } catch ( Exception ioe)
      {
        throw new SearchException(ioe);
      } finally
      {
        if (objIndexReader == null)
        {
          closeReader(objReader);
        }
      }
      return numDocs;
  }

}
