package org.apache.lucene.analysis.chinesesegmenter;
import java.util.ArrayList;

import org.apache.lucene.analysis.standard.StandardAnalyzer;
import org.apache.lucene.document.Document;
import org.apache.lucene.queryParser.MultiFieldQueryParser;
import org.apache.lucene.queryParser.QueryParser;
import org.apache.lucene.search.BooleanClause;
import org.apache.lucene.search.BooleanQuery;
import org.apache.lucene.search.Hits;
import org.apache.lucene.search.IndexSearcher;
import org.apache.lucene.search.Query;
import org.apache.lucene.search.Searcher;
import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.analysis.WhitespaceAnalyzer;



public class QueryRecords
{
	public QueryRecords() 
	{
	}

	/*
	*lucene ԭ������
	*/ 
	public ArrayList queryRecords(String searchkey,String dbpath,String searchfield)
	{
		ArrayList list= null;
		try{
			Searcher searcher = new IndexSearcher(dbpath);
			//Query query = new QueryParser(searchfield,new StandardAnalyzer()).parse(searchkey);
			Query query = new QueryParser(searchfield,new WhitespaceAnalyzer()).parse(searchkey);
			Hits hits=searcher.search(query);
			if(hits!= null)
			{
				list= new ArrayList();
				int temp_hitslength=hits.length();
				Document doc= null;
				for(int i=0;i<temp_hitslength;i++)
				{
					doc=hits.doc(i);
					list.add(doc.get("fieldtitle"));
					list.add(doc.get("fieldcontent"));
				}
			}
		}catch(Exception ex){
			ex.printStackTrace();
		}
		return list;
	}

	public static void searchIndex() throws Exception {
        IndexSearcher searcher =  new IndexSearcher("F:\\eclipse\\workspace\\lucene\\xiong");
        Analyzer analyzer = new CJKAnalyzer();
        //BooleanQuery query = new BooleanQuery();

       // Query mQuery=MultiFieldQueryParser.parse(new String[]{"�imic 汉字", "测试����", "����变化"},new String[]{"title","title","body"},analyzer);
        Query query=MultiFieldQueryParser.parse("测试����",new String[]{"title","body","remark"},new BooleanClause.Occur[]{BooleanClause.Occur.SHOULD,BooleanClause.Occur.SHOULD,BooleanClause.Occur.SHOULD},analyzer);
        //query.add(mQuery,BooleanClause.Occur.MUST);

        System.out.println("ToString="+query.toString());
        Hits results = searcher.search(query);
        System.out.print("result length:"+results.length());
        printResults(results);
    }

      public static void printResults(Hits results) throws Exception {
        int length = results.length();
        System.out.println("===============================================================");
        for ( int i = 0 ; i< length ; i++) {
          Document docs = results.doc(i);
          System.out.println("ID ["+docs.get("ID")+"] Title ["+docs.get("title")+"] body ["+docs.get("body")+"] remark ["+docs.get("remak")+"]" +  docs.get("termVector"));
        }
      }
      
	public static void main(String[] args)
	{
		try {
			searchIndex();
		} catch (Exception e) {
			// TODO �Զ���� catch ��
			e.printStackTrace();
		}
		
		/**
		String sch = "this";
		
		QueryRecords temp= new QueryRecords();
		ArrayList list= null;
		list=temp.queryRecords(sch,"D:\\eclipse\\workspace\\lucene\\xiong","fieldtitle");

		for(int i=0;i<list.size();i++)
		{
			System.out.println((String)list.get(i));
		}
		*/
	}
}
