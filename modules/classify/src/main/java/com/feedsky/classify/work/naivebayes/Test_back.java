package com.feedsky.classify.work.naivebayes;

import java.io.File;
import java.io.FileInputStream;

import com.feedsky.classify.train.naivebayes.ClazzResult;
import com.feedsky.classify.util.FileUtil;

/**
 * @author tongxiaojun
 */
public class Test_back {
	private static Classifyer1 c;
	
	public Test_back() {
		super();
		System.out.println("start load test Clazz...");
		c = new Classifyer1("D:\\projectsvn\\trunk\\classify\\doc\\clazz.txt","D:\\projectsvn\\trunk\\classify\\sogou\\code.txt","D:\\projectsvn\\trunk\\classify\\dict");
		System.out.println("success!");
	}
	public static void main(String[] args) {
		File dir = new File("D:\\projectsvn\\trunk\\classify\\sogou\\SogouC\\ClassFile");
		Test_back test = new Test_back();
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
					String content = FileUtil.LoadContentByInputStream(new FileInputStream(child), "GBK");
					ClazzResult result = c.consider(content);
					//System.out.println(result.clazz);
					
					if(clazz.equals(result.clazz)){
						total ++;
					}else{
						totalOther ++;
						System.out.println(child +"class"+result.clazz);
					}
					
					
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
