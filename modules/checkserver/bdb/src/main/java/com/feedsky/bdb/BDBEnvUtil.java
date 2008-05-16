package com.feedsky.bdb;
import java.io.File;  
import java.util.HashMap;  
   
import com.sleepycat.je.Environment;  
import com.sleepycat.je.EnvironmentConfig;  
   
 public class BDBEnvUtil {  
   private static HashMap<String ,Environment> map=new HashMap<String ,Environment>();  
   
   public static Environment getEnv(String envLocation) throws Exception{  
     Environment env=map.get(envLocation);  
     if(env==null){  
       env=openEnv(envLocation);  
       System.out.println(env);  
     }  
     return env;  
   }
   
   private static Environment openEnv(String envLocation) throws Exception{  
     EnvironmentConfig envConf = new EnvironmentConfig();  
     envConf.setAllowCreate(true);  
     envConf.setTxnNoSync(true);  
     envConf.setReadOnly(false);  
     Environment env= new Environment(new File(envLocation), envConf);  
     map.put(envLocation, env);  
     return env;  
   }  
     
   public static void closeEnv(Environment env) throws Exception{  
     env.sync();  
     env.cleanLog();  
     env.close();  
   }  
 }  