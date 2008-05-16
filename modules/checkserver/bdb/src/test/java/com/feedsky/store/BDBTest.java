package com.feedsky.store;
 import com.feedsky.bdb.BDBEnvUtil;
import com.feedsky.bdb.BDBUtil;
import com.sleepycat.je.Database;  
 import com.sleepycat.je.DatabaseEntry;  
 import com.sleepycat.je.Environment;  
 import com.sleepycat.je.LockMode;  
import com.sleepycat.je.OperationStatus;  
   
 public class BDBTest {  
   public static void main(String[] args) throws Exception{  
     Environment env=BDBEnvUtil.getEnv("D:/projectsvn/trunk/StoreServer/bd");  
     BDBUtil myDb1=new BDBUtil();  
     //两个Database对象对同一个库操作，库名字为bdb2  
     String dbName="bdb2";  
     Database db1=myDb1.openDB(env, dbName, true);//可以写入  
     BDBUtil myDb2=new BDBUtil();  
     Database db2=myDb2.openDB(env, dbName, false);//只读  
       
     String aKey = "mykey_";  
     String aData = "my_data_有SQL部分，i18n部分，及xml部分及函数部";  
     DatabaseEntry theKey = new DatabaseEntry();  
     DatabaseEntry theData = new DatabaseEntry();  
     theKey.setData((aKey).getBytes("UTF-8"));  
     theData.setData((aData).getBytes("UTF-8"));  
     db1.put(null, theKey, theData);//db1是可写的库，写入记录。  
       
     DatabaseEntry theData2=new DatabaseEntry();  
     //db2读取db1写入的数据。  
     if (db2.get(null, theKey, theData2, LockMode.DEFAULT) == OperationStatus.SUCCESS) {  
       System.out.println(new String(theData2.getData(),"UTF-8"));  
     }  
       
     myDb1.closeDB(db1);  
     myDb2.closeDB(db2);  
   }  
 }  
