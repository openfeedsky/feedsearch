package com.feedsky.classify.train;

import com.feedsky.classify.train.naivebayes.GeneratorDirectory;

/**
 * @author tongxiaojun
 */
public class Test {
	private static String lietuDict = "D:\\projectsvn\\trunk\\classify\\dict";//猎兔的词典文件
	private static String srcDir = "D:\\projectsvn\\trunk\\classify\\sogou\\SogouC\\ClassFile";//索引源目录
	private static String indexDir = "D:\\projectsvn\\trunk\\classify\\indexFile";//索引目录
	private static String generatorFile = "D:\\projectsvn\\trunk\\classify\\test333.txt";//生成的二维文件
	private static String codeFile = "D:\\projectsvn\\trunk\\classify\\sogou\\code.txt";// 对照文件
	public static void main(String[] args){
//		TrainIndex index = new TrainIndex();
//		index.generatorIndex(srcDir, indexDir,lietuDict);
		
		GeneratorDirectory mm = new GeneratorDirectory();
		mm.generatorClazzFile(indexDir, generatorFile , codeFile);
		
	}
}
