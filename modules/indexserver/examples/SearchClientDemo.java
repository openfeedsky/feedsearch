package Demo;

import java.rmi.Naming;

import org.apache.lucene.index.Term;
import org.apache.lucene.search.BooleanQuery;
import org.apache.lucene.search.Hits;
import org.apache.lucene.search.MultiSearcher;
import org.apache.lucene.search.RemoteSearchable;
import org.apache.lucene.search.Searchable;
import org.apache.lucene.search.Sort;
import org.apache.lucene.search.TermQuery;
import org.apache.lucene.search.BooleanClause.Occur;

public class SearchClientDemo {
	public static void main(String[] args) {
    	try {
			Searchable s = (Searchable)Naming.lookup("//192.168.40.5:30000/searchable"); //得到接口        	
			RemoteSearchable searcher = new RemoteSearchable(s); //包装 RMI 的 searchable 接口 
			MultiSearcher multi = new MultiSearcher(new RemoteSearchable[]{searcher});
			
			//返回 Document 数量
			System.out.println("maxDoc:"+multi.maxDoc());
			
			//Create Query
			BooleanQuery query=new BooleanQuery();
			
			TermQuery termQuery3=new TermQuery(new Term("itemContent","日本"));
			query.add(termQuery3,Occur.SHOULD);
			
			TermQuery termQuery4=new TermQuery(new Term("itemContent","中国"));
			query.add(termQuery4,Occur.MUST);
			
			//Set sort
			Sort sort = new Sort();
			sort.setSort("itemPubdate",true);
			
			long runtime=System.currentTimeMillis();
			Hits hits2 = multi.search(query,sort); //search and retrun hits(结果集合) 
			System.out.println("hits length = "+hits2.length());
			System.out.println("runtime ="+(System.currentTimeMillis()-runtime)/1000f+" ms");
			
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

}
