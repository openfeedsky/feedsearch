package com.feedsky.search.client;

import java.io.IOException;
import java.rmi.Naming;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Vector;

import org.apache.log4j.Logger;
import org.apache.lucene.index.Term;
import org.apache.lucene.search.BooleanQuery;
import org.apache.lucene.search.Hits;
import org.apache.lucene.search.MultiSearcher;
import org.apache.lucene.search.RemoteSearchable;
import org.apache.lucene.search.Searchable;
import org.apache.lucene.search.Sort;
import org.apache.lucene.search.TermQuery;
import org.apache.lucene.search.BooleanClause.Occur;

import com.feedsky.search.conf.ServerInfo;
import com.feedsky.search.conf.ServerInfoReader;

public class RemoteLuceneConnector {
	private static Logger logger = Logger.getLogger(RemoteLuceneConnector.class);
	private RemoteSearchable[] remoteSearchers;
	private String FILE_PATH;

	public RemoteLuceneConnector() {
	}

	public void setFILE_PATH(String file_path) {
		FILE_PATH = file_path;
	}

	private synchronized void makeRemoteSearchables() {
		ServerInfoReader serverInfoReader = new ServerInfoReader();
		if (FILE_PATH != null)
			serverInfoReader.setFILE_PATH(FILE_PATH);
		ArrayList searcherList = serverInfoReader.getNameList();
		
		if (searcherList != null)
			logger.info("PATH FILE:"+FILE_PATH+" Number of Machines=" + searcherList.size());
		Vector v = new Vector();
		// int index=0;
		for (Iterator i = searcherList.iterator(); i.hasNext();) {
			ServerInfo serverInfo = (ServerInfo) i.next();
			String machinename = "//" + serverInfo.getIpAddr() + ":" + serverInfo.getPortNum() + "/searchable";
			try {
				Searchable s = (Searchable) Naming.lookup(machinename);
				RemoteSearchable searcher = new RemoteSearchable(s);
				v.add(searcher);
				logger.info("add service success! "+machinename);
			} catch (Exception ee) {
				System.out.println("Exception in getting Remote Object: "+ ee.getMessage() +" server:"+machinename);
			}
		}
		remoteSearchers = new RemoteSearchable[v.size()];
		if (remoteSearchers != null)
			logger.info(" Connect Machine: " + remoteSearchers.length);
		for (int i = 0; i < remoteSearchers.length; i++)
			remoteSearchers[i] = (RemoteSearchable) v.get(i);
	}

	public RemoteSearchable[] getRemoteSearchers() {
		makeRemoteSearchables();
		return remoteSearchers;
	}

	// 程序测试
	// 模拟 n 个客户端 以 每 x 秒间隔从sogou 日志库中取得对应词语 并发送请求 计算 记录 返回 时间
	// 计算平均 相应时间 可以服务的最大客户数目
	public static void main(String[] args) {
		RemoteLuceneConnector rlc = new RemoteLuceneConnector();
		rlc.setFILE_PATH("D:/projectsvn/trunk/indexserver/conf/cluster.xml");
		RemoteSearchable[] rs = rlc.getRemoteSearchers();

		try {
			MultiSearcher multi = new MultiSearcher(rs);
			System.out.println(multi.maxDoc());

			long startTime = System.currentTimeMillis();
			long runtime = 0;
			Sort sort = new Sort();
			sort.setSort("feedRank", true);

			for (int i = 0; i < 10000; i++) {
				BooleanQuery query = new BooleanQuery();

				TermQuery termQuery3 = new TermQuery(new Term("keyword",
						"日本"));
				query.add(termQuery3, Occur.SHOULD);

				TermQuery termQuery4 = new TermQuery(new Term("keyword",
						"中国"));
				query.add(termQuery4, Occur.MUST);

				runtime = System.currentTimeMillis();
				Hits hits2 = multi.search(query, sort);
				System.out.println("hits length = " + hits2.length());
				System.out.println("runtime ="
						+ (System.currentTimeMillis() - runtime) + " ms");// +multi.docFreq(new
																			// Term("itemTitle","google")));

				try {
					Thread.sleep(10);
				} catch (InterruptedException e) {
					e.printStackTrace();
				}
			}
			long endTime = System.currentTimeMillis();
			System.out.println("endTime = " + (endTime - startTime));

		} catch (IOException e) {
			e.printStackTrace();
		}

		System.out.println(rs);
	}

}
