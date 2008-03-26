package com.feedsky.dict;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.apache.log4j.Logger;

import com.feedsky.classify.util.FileUtil;


/**
 * 核心字典，保存有词的 IDF IG 分类 词性 等信息。
 * @author tongxiaojun
 *
 */
public class WordDicts {
	private static Logger logger = Logger.getLogger(WordDicts.class);
	//IDF   字典
	private IDFDict idfDict ;
	//clazz 字典
	private ClazzDict clazzDict ;
	private static WordDicts wordDict; 
	private String codeFile = "";
	
	public static WordDicts getInstance(String dictName){
		try {
			if(wordDict==null){
				wordDict = new WordDicts(dictName);
				return wordDict;
			}
		} catch (DictException e) {
			logger.info("Error! on getWordDictInstance! ");
			System.exit(0);
		}
		return null;
	}
	
	
	public WordDicts(String dictName) throws DictException {
		idfDict = IDFDict.getIDFDictInstance();
		clazzDict = ClazzDict.getClazzDictInstance(dictName);
	}
	
	public WordDicts(String clazz,String code,String dictName) throws DictException {
		idfDict = IDFDict.getIDFDictInstance();
		clazzDict = new ClazzDict(clazz,code,dictName);
	}
	
	public String getCodeChinese(String code){
		String codeChinese = clazzDict.getCodeChinese(code);
		return codeChinese;
	}
	

	public float getWordIDF(String word) throws DictException{
		Object object = idfDict.get(word);
		if(object!=null){
			return (Float)object;
		}
		return 0f;
	}

	
	public float getClazzValue(String keyword,String clazzCode) throws DictException{
		Object object = clazzDict.getClazzValue(keyword,clazzCode);
		if(object!=null){
			return (Float)object;
		}
		return 0f;
	}
	
	/**
	 * //得到分类的code数组列表
	 * @param codeFile code对照表的文件路径
	 * @return
	 */
	public  String[] getClazzArray(){
		return clazzDict.getClassCodeArray();
	}
	
	
	/*//IDF 词典
	private HashMap IDFDict = new HashMap();
	//分类 词典
	//private HashMap CLAZZDict;
	
	private String clazzFile = "";
	
	private static final WordDicts wordDict = new WordDicts();
	
	private String codeFile = "";
	
	private static Map clazzMap = new HashMap();
	
	private static Map codeMap = new HashMap();
	
	private static Map<String,String> codeChineseMap = new HashMap<String,String>();
	
	private static String classCodeArray[];
	
	private WordDicts() {
		super();
	}
	public static WordDicts getInstance(){
		return wordDict;
	}
	*//**
	 * 初始化类
	 *//*
	public void init(String clazzFile, String codeFile){
		this.clazzFile = clazzFile;
		this.codeFile = codeFile;
		
		ReadDict dict = new ReadDict();
		if(clazzMap.keySet().size() == 0){
			clazzMap = dict.readDict(clazzFile);
		}
		if(codeMap.keySet().size() == 0){
			initCodeFile();
		}		
	}
	
	public void init(String clazzFile, String codeFile,String IDFFile){
		this.clazzFile = clazzFile;
		this.codeFile = codeFile;
		
		ReadDict dict = new ReadDict();
		if(clazzMap.keySet().size() == 0){
			clazzMap = dict.readDict(clazzFile);
		}
		if(codeMap.keySet().size() == 0){
			initCodeFile();
		}
		
		if(IDFDict.keySet().size() == 0){
			IDFDict = dict.readIDFDict(IDFFile);
		}
		
	}
	
	
	*//**
	 * 初始化类
	 *//*
	public void init(){
		
		ReadDict dict = new ReadDict();
		clazzMap = dict.readDict(clazzFile);
		initCodeFile();
	}
	
	
	public void initCodeFile(){
		
		List lines = FileUtil.LoadLines(codeFile);
//		classCodeArray = new String[lines.size()];
		
		int size = 0;
	    for (Iterator iter = lines.iterator(); iter.hasNext();) {
			String line = (String) iter.next();
			if((!line.equals("")) && (line.indexOf(",") != -1)){
				size ++;
			}
			
		}
	    classCodeArray = new String[size];
		int i=0;
		for (Iterator iter = lines.iterator(); iter.hasNext();) {
			String line = (String) iter.next();
			if((!line.equals("")) && (line.indexOf(",") != -1)){
				 String str[] = line.trim().split(",");
				
				 if(str.length > 1){
					 String code = str[0].trim();
					 String chinese = str[1].trim();
					 codeMap.put(code,i);
					 classCodeArray[i] = code;
					 codeChineseMap.put(code,chinese);
				 }
				 i++;
			 }
			
		}

	}
	
	public String getCodeChinese(String code){
		String codeChinese = codeChineseMap.get(code);
		return codeChinese;
	}
	
	*//**
	 * 获得一个词的 IDF 数值
	 * @return IDF
	 *//*
	public float getWordIDF(String word){
		Object object = IDFDict.get(word);
		if(object!=null){
			return (Float)object;
		}
		return 0;
	}
	
	*//**
	 * 获得一个词分类数值 细节信息的集合
	 * @param word
	 * @return
	 *//*
	public KeywordClazz getClazzInfo(String word){
		Object object = clazzMap.get(word);
		if(object!=null){
			KeywordClazz clazzInfoList =(KeywordClazz)object;
			return clazzInfoList;
		}
		return null;
	}
	
	public float getClazzValue(String keyword,String clazz){
		Object object = clazzMap.get(keyword);
		if(object!=null){
	    	String value[] = (String[])clazzMap.get(keyword);
	    	int num = ((Integer)(codeMap.get(clazz))).intValue();
	    	float result = Float.parseFloat(value[num]);
	    	return result;
	    	
			
//			ClassInfoList clazzInfoList =(ClassInfoList)object;
//			return clazzInfoList.getValue(clazz);
		}
		return 0;
	}
	
	
	*//**
	 * 得到词性信息
	 * @return
	 *//*
	public String[] getHandle(){
		
		return null;
	}
	
	*//**
	 * //得到分类的code列表
	 * @param codeFile code对照表的文件路径
	 * @return
	 *//*
//	public static List getClazzList(String codeFile){
//		//TODO 返回一个分类列表
//		List lines = FileUtil.LoadLines(codeFile);
//		List clazzCodeList = new ArrayList();
//		for (Iterator iter = lines.iterator(); iter.hasNext();) {
//			String line = (String) iter.next();
//			if((!line.equals("")) && (line.indexOf(",") != -1)){
//				 String str[] = line.trim().split(",");
//				
//				 if(str.length > 1){
//					 String code = str[0].trim();
//					 clazzCodeList.add(code);
//				 }
//			 }
//			
//		}
//		return clazzCodeList;
//	}
	
	*//**
	 * //得到分类的code数组列表
	 * @param codeFile code对照表的文件路径
	 * @return
	 *//*
//	public static String[] getClazzArray(String codeFile){
//		//TODO 返回一个分类列表
//		List lines = FileUtil.LoadLines(codeFile);
//		String classCodeArray[] = new String[lines.size()];
//		int i = 0;
//		for (Iterator iter = lines.iterator(); iter.hasNext();) {
//			String line = (String) iter.next();
//			if((!line.equals("")) && (line.indexOf(",") != -1)){
//				 String str[] = line.trim().split(",");
//				
//				 if(str.length > 1){
//					 String code = str[0].trim();
//					 classCodeArray[i] = code;
//				 }
//				 i++;
//			 }
//			
//			
//		}
//		return classCodeArray;
//	}
	
	
	*//**
	 * //得到分类的code数组列表
	 * @param codeFile code对照表的文件路径
	 * @return
	 *//*
//	public  String[] getClazzArray(){
//		//TODO 返回一个分类列表
//		List lines = FileUtil.LoadLines(codeFile);
//		String classCodeArray[] = new String[lines.size()];
//		int i = 0;
//		for (Iterator iter = lines.iterator(); iter.hasNext();) {
//			String line = (String) iter.next();
//			if((!line.equals("")) && (line.indexOf(",") != -1)){
//				 String str[] = line.trim().split(",");
//				
//				 if(str.length > 1){
//					 String code = str[0].trim();
//					 classCodeArray[i] = code;
//				 }
//				 i++;
//			 }
//			
//			
//		}
//		return classCodeArray;
//	}
	
	

	public void setClazzFile(String clazzFile) {
		this.clazzFile = clazzFile;
	}
	public void setCodeFile(String codeFile) {
		this.codeFile = codeFile;
	}
	public static Map getClazzMap() {
		return clazzMap;
	}
	public static void setClazzMap(Map clazzMap) {
		WordDicts.clazzMap = clazzMap;
	}
	public static String[] getClassCodeArray() {
		return classCodeArray;
	}
	public static void setClassCodeArray(String[] classCodeArray) {
		WordDicts.classCodeArray = classCodeArray;
	}*/
	
}
