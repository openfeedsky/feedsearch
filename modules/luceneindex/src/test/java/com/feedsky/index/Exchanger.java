package com.feedsky.index;

import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.lucene.analysis.KeywordAnalyzer;
import org.apache.lucene.document.Document;
import org.apache.lucene.document.Field;
import org.apache.lucene.index.IndexReader;
import org.apache.lucene.index.IndexWriter;
import org.apache.lucene.store.Directory;
import org.apache.lucene.store.FSDirectory;

import com.feedsky.luceneindex.util.EncryptUtil;

public class Exchanger {

	public static void main(String[] args) {
		try {
			Directory dir = FSDirectory.getDirectory("C:\\temp\\link_index");
			IndexReader reader =IndexReader.open(dir);
			
			Directory dir2 = FSDirectory.getDirectory("c:\\temp\\link_index4");
			IndexWriter writer = new IndexWriter(dir2,new KeywordAnalyzer());
			
			int max = reader.maxDoc();
			for (int i = 0; i < max; i++) {
				Document doc = reader.document(i);
				String linkTxt = doc.get("linkTxt");
				String linkType = doc.get("linkType");
				String pageLink = doc.get("pageLink");
				String pageToLink = doc.get("pageToLink");
				String site =doc.get("site");
				String toSite= doc.get("toSite");
				
				Pattern pattern = Pattern.compile("\\/?(\\w+\\.(asp|php|html|htm|shtml|xml|aspx|do)(\\?.*)?)?$");
				Matcher matcher= pattern.matcher(site);
				site = matcher.replaceAll("");
				
				Matcher matcher2= pattern.matcher(toSite);
				toSite = matcher2.replaceAll(""); 
				
				Document doc2 = new Document();
				doc2.add(new Field("linkTxt", ""+linkTxt, Field.Store.YES, Field.Index.TOKENIZED) );
				doc2.add(new Field("linkType", ""+linkType, Field.Store.YES, Field.Index.UN_TOKENIZED) );
				doc2.add(new Field("pageLink", ""+pageLink, Field.Store.YES,Field.Index.UN_TOKENIZED) );
				doc2.add(new Field("pageToLink", ""+pageToLink, Field.Store.YES, Field.Index.UN_TOKENIZED) );
				doc2.add(new Field("site", ""+site, Field.Store.YES, Field.Index.UN_TOKENIZED) );
				doc2.add(new Field("toSite", ""+toSite, Field.Store.YES, Field.Index.UN_TOKENIZED) );
				
				String siteMd5 = EncryptUtil.getLinkMd5(site, "utf-8");
				String toSiteMd5 = EncryptUtil.getLinkMd5(toSite, "utf-8");
				
				doc2.add(new Field("siteMd5", ""+siteMd5, Field.Store.YES, Field.Index.UN_TOKENIZED) );
				doc2.add(new Field("toSiteMd5", ""+toSiteMd5, Field.Store.YES, Field.Index.UN_TOKENIZED) );
				writer.addDocument(doc2);
				System.out.println("index success: linkTxt:"+site +" "+toSite);
			}
			writer.close();
			
		} catch (IOException e) {System.out.println("error! e:"+e);}

	}

}
