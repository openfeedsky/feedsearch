//名称: 测速器
//功能: 可以提供速度测试的类
package com.feedsky.indexserver.utils;

public class Speeder {
	private long start;
	private long end;
	
	public static void main(String[] args) throws InterruptedException {
		Speeder sp= new Speeder();
		sp.start();
		Thread.sleep(100);
		sp.end();
		sp.print("sleep time");
	}
	
	public void start(){
		start = System.currentTimeMillis();
	}
	
	public void end(){
		end = System.currentTimeMillis();
	}
	
	public long time(){
		return end - start;
	}
	
	public void print(String head){
		System.out.println(head+" "+(end-start)+" ms");
	}
	
	

}
