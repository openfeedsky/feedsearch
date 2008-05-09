package com.feedsky.indexserver.pool;

import java.util.Vector;

import com.feedsky.indexserver.exception.IndexManagerException;

public abstract class ObjectPool{

       protected Vector<Object> locked, unlocked;
       public abstract Object create(String indexPath)throws IndexManagerException;
       public abstract void createAll() throws IndexManagerException;
       abstract boolean validate(Object o);
       public abstract void expire(Object o) throws IndexManagerException;
       public abstract void closeAll()throws IndexManagerException;
       
       ObjectPool(){
              locked = new Vector<Object>( );
              unlocked = new Vector<Object>( );
       }
             
       public synchronized Object checkOut( ) throws IndexManagerException, InterruptedException{
              Object o;
              //如果unlocked队列不为空，则遍历
             do{
            	 if (unlocked.size () > 0){
         	  		o =  unlocked.firstElement();
                        if (validate(o)){
                     	   	unlocked.remove(o);
                     	   	locked.addElement(o);
                             return o;
                        }
           }else{
        	  // System.out.println(" waiting for "+10+"ms");
        	   this.wait();
           }
               //this.notifyAll();	 
          }while(true);
       }
       


       
       public synchronized void checkIn(Object o){
              locked.remove(o);
              unlocked.addElement(o);
              this.notifyAll();
       }

}

