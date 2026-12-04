package com.feedsky.classify.train.index;

import java.io.IOException;

import org.apache.log4j.Logger;
import org.apache.lucene.document.Document;
import org.apache.lucene.document.Field;
import org.apache.lucene.index.IndexReader;
import org.apache.lucene.index.IndexWriter;
import org.apache.lucene.store.Directory;
import org.apache.lucene.store.FSDirectory;

//将多个索引文件合并成为一个
/**
 * @author tongxiaojun
 */
public class IndexMerger {
	private static Logger logger = Logger.getLogger(IndexMerger.class);
	
	public static void main(String[] args) {
		// args 第一参数为输出目录，以后的目录为子索引目录
		if(args.length>2){
			String outDirName = args[0];
			String [] subIndexdirNames= new String[args.length-1];
			for (int i = 1; i < args.length; i++) {
				subIndexdirNames[i-1]=args[i];
			}
			mergerDir(outDirName,subIndexdirNames);
			
		}else{
			System.out.println("输入参数有错误！");
		}	
	}
	
	//合并目录 输入参数是目录名称
	public static void mergerDir(String outIndexDirName,String [] subIndexDirNames){
		//初始化输出索引目录
		FSDirectory outDir = null;
		try {
			outDir = FSDirectory.getDirectory(outIndexDirName);
		} catch (IOException e1) {
			logger.info(e1);
			e1.printStackTrace();
		}
		
		//初始化子索引目录
		Directory [] subIndexDirs= new Directory[subIndexDirNames.length];
		try {
			for (int i = 0; i < subIndexDirNames.length; i++) {
				FSDirectory directory = FSDirectory.getDirectory(subIndexDirNames[i]);
				subIndexDirs[i]=directory;
			}
		} catch (IOException e) {
			logger.info(e);
		}
		
		mergerIndexDir(outDir,subIndexDirs);
	}
	
	//合并索引 参数是索引对象
	public static void mergerIndexDir(Directory outDir,Directory [] indexDirs){
		try {
			IndexWriter writer = null;
			outDir.clearLock("write.lock");
			if (IndexReader.indexExists(outDir)) {
				writer = new IndexWriter(outDir, null, false);
			} else {
				writer = new IndexWriter(outDir, null, true);
			}
			Document doc = getDocument();
			writer.addDocument(doc);
			writer.close();
			
			writer.addIndexes(indexDirs);
		} catch (Exception e) {
			logger.info(e);
			e.printStackTrace();
		}
	}
	
	public static Document getDocument(){
		Document doc = new Document();
		doc.add(new Field("fileName","hello", Field.Store.YES,Field.Index.UN_TOKENIZED));
		return doc;
	}
}
