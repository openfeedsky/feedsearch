package org.apache.lucene.analysis.chinesesegmenter;
import java.io.IOException;
import org.apache.lucene.index.IndexWriter;
import org.apache.lucene.analysis.Analyzer;

import org.apache.lucene.document.Document;
import org.apache.lucene.document.Field;
import org.apache.lucene.analysis.WhitespaceAnalyzer;

/** 
 * LuceneIndexExample class provides a simple
 * example of indexing with Lucene.  It creates a fresh
 * index called "index-1" in a temporary directory every
 * time it is invoked and adds a single document with a
 * single field to it.
 */
public class LuceneIndexExample
{
	
	public static  void test()
	{
		
	}
	//IndexWriter writer =
    //    new IndexWriter(indexDir, analyzer, createFlag);
    public static  void AddDocument1(String Title, String Content) throws IOException
    {
    	String Directory = "D:\\eclipse\\workspace\\lucene\\xiong";
        Document doc = new Document();
        IndexWriter writer = new IndexWriter(Directory, new WhitespaceAnalyzer(),true);
        ChineseSegmenter cs= ChineseSegmenter.getGBSegmenter();    //��ʼ������
 
        doc.add(new Field("title", cs.segmentLine(Content, " "), Field.Store.YES,Field.Index.TOKENIZED) );
        try
        { 
            writer.addDocument(doc);
        }
        catch(IOException ex)
        {
            System.out.println("wrong");
            ex.printStackTrace();
        }
    }
    
    public static void buildIndex(int id, IndexWriter writer) throws Exception {
    	
    	Analyzer analyzer = new CJKAnalyzer();
        if (id == 1)
          writer = new IndexWriter("F:\\eclipse\\workspace\\lucene\\xiong", analyzer, true);

        Document doc = new Document();
        Field field = new Field("ID", String.valueOf(id),Field.Store.YES,Field.Index.UN_TOKENIZED);
        doc.add(field);
        doc.add(new Field("title", "��m��m�汉字节",Field.Store.COMPRESS,Field.Index.TOKENIZED));
        doc.add(new Field("body", "测试索引",Field.Store.COMPRESS,Field.Index.TOKENIZED));
        doc.add(new Field("remak", "�标题",Field.Store.YES,Field.Index.UN_TOKENIZED));
       // doc.add(new Field("termVector", "����变化验室 ",Field.Store.YES,Field.Index.TOKENIZED, 233));
        doc.setBoost(6f);
        writer.addDocument(doc);
        if (id % 5000 == 0)
          writer.optimize();
        if (id == 1)
        writer.close();
      }
    
    public static void main(String args[]) throws Exception
    {
    	buildIndex(1,null);	//��������
    	//System.out.println("ok");
    	/**	lucene ԭ��
        String text = "This is the text to To index with Lucene luanzhaodong";
        String text1 = " * LuceneIndexExample class provides a simple * example of indexing with Lucene.  It creates a fresh * index called index-1 in a temporary directory every";
        
        String indexDir = "D:\\eclipse\\workspace\\lucene\\xiong";
            
        Analyzer analyzer = new StandardAnalyzer();
        boolean createFlag = true;
        //boolean createFlag = false;
   
        IndexWriter writer =
            new IndexWriter(indexDir, analyzer, createFlag);
        Document document  = new Document();

        document.add(new Field("fieldtitle", text, Field.Store.YES,Field.Index.TOKENIZED) );
        document.add(new Field("fieldcontent", text1, Field.Store.YES,Field.Index.TOKENIZED) );
        writer.addDocument(document);
        writer.close();
        */
    }
}
