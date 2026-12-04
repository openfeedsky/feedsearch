package com.feedsky.classify.work.knn;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;

import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.document.Document;
import org.apache.lucene.index.IndexReader;
import org.apache.lucene.index.Term;
import org.apache.lucene.search.BooleanQuery;
import org.apache.lucene.search.Hits;
import org.apache.lucene.search.IndexSearcher;
import org.apache.lucene.search.TermQuery;
import org.apache.lucene.search.BooleanClause.Occur;
import org.apache.lucene.store.Directory;
import org.apache.lucene.store.FSDirectory;

import com.feedsky.classify.analyzer.CnAnalyzer;
import com.lietu.seg.result.CnToken;
import com.lietu.seg.result.Tagger;

/**
 * @author tongxiaojun
 */
public class KNNClassify {

	public IndexReader reader;
	public IndexSearcher searcher;

	public static void main(String[] args) {
		File trainDir= new File("F:\\sogou\\SogouC\\class\\");
		Directory dir = null;

		try {
			dir = FSDirectory.getDirectory(args[0]);
			dir.clearLock("write.lock");
			IndexReader reader = null;
			Analyzer analyzer = new CnAnalyzer();
			reader = IndexReader.open(dir);
			
			KNNClassify classify = new KNNClassify();
			classify.reader = reader;
			
			IndexSearcher searcher = new IndexSearcher(reader);
			classify.searcher = searcher;
			
			classify.visitAllFilesAndIndex(trainDir, dir);
			

		} catch (IOException e1) {
			e1.printStackTrace();
		}

	}
	
	public void visitAllFilesAndIndex(File aFile, Directory dir) {
		int count=0;
		if (aFile.isDirectory()) {
			System.out.println(aFile);
			String[] children = aFile.list();
			for (int i = 0; i < children.length; i++) {
				visitAllFilesAndIndex(new File(aFile, children[i]), dir);
			}
		} else {
			addToIndex(aFile, dir, count);
		}
	}

	private void addToIndex(File file, Directory dir, int count) {
		String dirName = file.getParentFile().getName();
		try {
			BufferedReader input = new BufferedReader(new InputStreamReader(new FileInputStream(file),"GBK"));
			String line = null;
			
			
			BooleanQuery query = new BooleanQuery();
			
			int keys =0;
			while ((line=input.readLine())!=null) {
				ArrayList tokens = Tagger.getFormatSegResult(line);
				for (int i = 0; i < tokens.size(); i++) {
					CnToken token = (CnToken)tokens.get(i);
					String text = token.termText;
					String type = token.type;
					
					String regex="[a-zA-Z]{4,}|[\u4E00-\u9fa5]{2,5}";
					boolean is = text.matches(regex);
					if(is==true && (type.matches("n.")/*||type.matches("a.")||type.matches("v.")*/)){
						query.add(new TermQuery(new Term("itemContent",text)),Occur.SHOULD);
						keys++;
					}
				}
				
				if(keys == 0){
					for (int i = 0; i < tokens.size(); i++) {
						CnToken token = (CnToken)tokens.get(i);
						String text = token.termText;
						String type = token.type;
						
						String regex="[a-zA-Z]{4,}|[\u4E00-\u9fa5]{2,5}";
						boolean is = text.matches(regex);
						if(is==true){
							query.add(new TermQuery(new Term("itemContent",text)),Occur.SHOULD);
							keys++;
						}
					}
				}
			}
			
			
			
			Hits hits = searcher.search(query);
			//System.out.println(query);
			//System.out.println(hits.length());
			
			int result = 0;
			
			for (int i = 0; i < hits.length()*0.2; i++) {
				Document doc = hits.doc(i);
				//System.out.println(dirName+" "+doc.get("dirname"));
				if(doc.get("dirname").equals(dirName)) {
					result++;
					//System.out.println(file.getName());
				}
			}
			
			double ok = 0;
			if(hits.length()!=0) {
				ok=(double)result/(hits.length()*0.4);	
			}
			//System.out.println(file.getName());
			System.out.println("result: "+result +" ok:" +ok);
			
			if(ok==0){
				System.out.println("query: "+query);
			}
			

		} catch (Exception e) {
			e.printStackTrace();
		}
			
		//System.out.println(file.getParent().split("/"));
		
		
	}

}
