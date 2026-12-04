//名称: 准确度测试类
//功能: 识别测试样本 计算识别准确度
package com.feedsky.classify.work.naivebayes;

import java.io.File;
import java.io.FileInputStream;
import java.util.ArrayList;

import org.apache.log4j.Logger;

import com.feedsky.classify.train.naivebayes.ClazzResult;
import com.feedsky.classify.util.FileUtil;

/**
 * @author tongxiaojun
 */
public class Test {
	private static Classifyer c;
	private static Logger logger = Logger.getLogger(Test.class);
	
	public Test() {
		super();
		System.out.println("start load test Clazz...");
		
		System.setProperty("clazz.path","D:/projectsvn/trunk/nlp_system/SentimentAnalysis/data/clazz.txt");
		System.setProperty("code.path","D:/projectsvn/trunk/nlp_system/SentimentAnalysis/data/code.txt");
		System.setProperty("dic.dir","D:\\projectsvn\\trunk\\nlp_system\\classify\\dict");
		
		System.setProperty("IDF.path","D:\\projectsvn\\trunk\\nlp_system\\classify\\feedskyDict\\IDFDict.txt");
		
		c = new Classifyer("dictName");
		
		//Classifyer c = new Classifyer("D:\\projectsvn\\trunk\\classify\\doc\\clazz.txt","D:\\projectsvn\\trunk\\classify\\sogou\\code.txt","D:\\projectsvn\\trunk\\classify\\dict");
		
		System.out.println("success!");
	}
	
	public static void main(String[] args) {
		File dir = new File("C:\\clazz3\\test");
		Test test = new Test();
		test.testDir(dir);
	}
	
	public void testDir(File aFile) {
		
		if (aFile.isDirectory()) {
			String[] children = aFile.list();
			long start = System.currentTimeMillis();
			float countd=0;
			int i=0;
			for (; i < children.length; i++) {
				File classDir = new File(aFile, children[i]);
				System.out.println(classDir.getAbsolutePath()+" name:"+classDir.getName());
				float d = test(classDir.getAbsolutePath(),classDir.getName());
				countd +=d;
			}
			
			long end = System.currentTimeMillis();
			long time = end-start;
			float v = (float)time/10000;
			
			float endCountd = countd/i;
			
			System.out.print("处理速度"+v+"ms/个"+" 准确度: "+endCountd);
		}
	}
	
	public float test(String testDir,String clazzName) {
		try{
			//Classifyer c = new Classifyer("D:\\projectsvn\\trunk\\classify\\doc\\clazz.txt","D:\\projectsvn\\trunk\\classify\\sogou\\code.txt","D:\\projectsvn\\trunk\\classify\\dict");
			//String parentFile = "D:\\projectsvn\\trunk\\classify\\sogou\\SogouC\\class\\C000007\\";
			System.out.println("start test: "+clazzName +"......");
			String parentFile = testDir;
			String clazz=clazzName;
			
			File f = new File(parentFile);
			float total = 0;
			float totalOther = 0;
			if(f.isDirectory()){
				File childs[] = f.listFiles();
				for(int i=0;i<childs.length;i++){
					File child = childs[i];
					String content = FileUtil.LoadContentByInputStream(new FileInputStream(child), "UTF-8");
					
					ArrayList results = c.getClazzValueList(content);
					/*ClazzResult result0 = c.consider(content);
					if(result0!=null)
					{
						System.out.println("分类:"+result0.clazz+" 分值:"+result0.getScore());
						System.out.println("正确分类: "+clazz +" 明确:"+ result0.getClearValue());
					}*/
					
					
					for (int j = 0; results!=null && j < results.size(); j++) {
						ClazzResult result = (ClazzResult)results.get(j);
						String classzz = result.clazz;
						Float score = result.score;
						System.out.println("clazz:"+classzz+" socre:"+score);
						if(j == 1){
							ClazzResult result1 = (ClazzResult)results.get(0);
							float score1 =result1.score;
							float mingque = (score1-score)/score1;
							System.out.println("明确度："+mingque);
							logger.info(mingque);
						}
					}
					
					if(results.size()>0){
						ClazzResult result = (ClazzResult) results.get(0);
						
						if(clazz.equals(result.clazz)){
							total ++;
						}else{
							totalOther ++;
							System.out.println("Error! "+child +" class "+result.clazz);
						}
					}
					
					System.out.println("=====================================");
					
				}
				
			}
			System.out.println("total:"+total);
			System.out.println("totalOther:"+totalOther);
			float j = (total+totalOther);
			float d = total/j;
			System.out.println("目录："+clazzName);
			System.out.println("丢失率："+(1-(total/j)));
			System.out.println("准确率:"+(total/j));
			System.out.println("--------------------------------");
			return d;
		}catch(Exception e){
			e.printStackTrace();
		}
		
		return 0;
	}
}
