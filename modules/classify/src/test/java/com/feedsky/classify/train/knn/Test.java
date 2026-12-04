package com.feedsky.classify.train.knn;

import java.io.File;
import java.io.IOException;

import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.analysis.WhitespaceAnalyzer;
import org.apache.lucene.index.IndexReader;
import org.apache.lucene.index.IndexWriter;
import org.apache.lucene.store.Directory;
import org.apache.lucene.store.FSDirectory;

import com.feedsky.classify.analyzer.CnAnalyzer;

/**
 * @author tongxiaojun
 */
public class Test {
	public static void main(String[] args) {
/*		String ns ="ns";
		String nb="nb";
		boolean a = ns.matches("ns|nb");
		boolean c = nb.matches("ns|nb");
		boolean d = nb.matches("(n.)");
		System.out.println(a+" "+c+" "+d);*/
/*		File trainDir= new File("D:\\projectsvn\\trunk\\classify\\indexFile");
		Directory dir = null;

		try {
			dir = FSDirectory.getDirectory(trainDir);
			dir.clearLock("write.lock");
			IndexWriter writer = null;
			Analyzer analyzer1 = new WhitespaceAnalyzer();
			Analyzer analyzer = new CnAnalyzer();
			
			if (IndexReader.indexExists(dir)) {
				writer = new IndexWriter(dir, analyzer, false);
			} else {
				writer = new IndexWriter(dir, analyzer, true);
			}
			
			writer.optimize();
			writer.close();

		} catch (IOException e1) {
			e1.printStackTrace();
		}
	}*/
		
		double a =0.797+0.944+0.767+0.744+0.742+0.934+0.8101898+0.813+0.74+0.827;
		double b=a/10;
		System.out.println(b);
	}
	
	
	
}
