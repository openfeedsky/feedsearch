#!/bin/sh
# -----------------------------------------------------------------------------
# Start/Stop Script for the Crawler system
#
# Required Environment Variables
#
#   JAVA_HOME       Points to the Java Development Kit installation.
#
#   Optional Environment Variables
# 
#   CRAWLER_HOME    Points to the OpenJMS installation directory.
#
#   JAVA_OPTS       Java runtime options used when the "run", "start", or
#                   "stop" command is executed.
CRAWLER_HOME=/home/spider/crawler
JAVA_OPTS="-Xmx128m -Xms64m"
cd ..
CP=$CLASSPATH
CP=$CP:$CRAWLER_HOME/classes
#CP=$CP:$CRAWLER_HOME/conf
CP=$CP:$CRAWLER_HOME/lib/crawler.jar
CP=$CP:$CRAWLER_HOME/lib/commons-httpclient-3.0.1.jar
CP=$CP:$CRAWLER_HOME/lib/commons-lang-2.1.jar
CP=$CP:$CRAWLER_HOME/lib/commons-logging-1.0.4.jar
CP=$CP:$CRAWLER_HOME/lib/commons-logging-api-1.0.4.jar
CP=$CP:$CRAWLER_HOME/lib/log4j-1.2.13.jar
CP=$CP:$CRAWLER_HOME/lib/concurrent-1.3.4.jar
CP=$CP:$CRAWLER_HOME/lib/openjms-net-0.7.7-alpha-3.jar
CP=$CP:$CRAWLER_HOME/lib/spice-jndikit-20050704.053804.jar
CP=$CP:$CRAWLER_HOME/lib/commons-codec-1.3.jar
CP=$CP:$CRAWLER_HOME/lib/jms-1.1.jar
CP=$CP:$CRAWLER_HOME/lib/openjms-common-0.7.7-alpha-3.jar
CP=$CP:$CRAWLER_HOME/lib/openjms-0.7.7-alpha-3.jar
CP=$CP:$CRAWLER_HOME/lib/asm-attrs-2.2.1.jar
CP=$CP:$CRAWLER_HOME/lib/cglib-nodep-2.1_3.jar
CP=$CP:$CRAWLER_HOME/lib/commons-beanutils-1.7.1-20061022.jar
CP=$CP:$CRAWLER_HOME/lib/commons-codec-1.3.jar
CP=$CP:$CRAWLER_HOME/lib/commons-collections-3.2.jar
CP=$CP:$CRAWLER_HOME/lib/commons-configuration-1.2.jar
CP=$CP:$CRAWLER_HOME/lib/commons-dbcp-1.2.1.jar
CP=$CP:$CRAWLER_HOME/lib/commons-digester-1.7.jar
CP=$CP:$CRAWLER_HOME/lib/commons-fileupload-1.1.1.jar
CP=$CP:$CRAWLER_HOME/lib/commons-httpclient-3.0.1.jar
CP=$CP:$CRAWLER_HOME/lib/commons-io-1.2.jar
CP=$CP:$CRAWLER_HOME/lib/commons-lang-2.1.jar
CP=$CP:$CRAWLER_HOME/lib/commons-logging-1.1.jar
CP=$CP:$CRAWLER_HOME/lib/commons-pool-1.3.jar
CP=$CP:$CRAWLER_HOME/lib/dom4j-1.6.1.jar
CP=$CP:$CRAWLER_HOME/lib/ehcache-1.2.3.jar
CP=$CP:$CRAWLER_HOME/lib/hibernate-3.2.0.ga.jar
CP=$CP:$CRAWLER_HOME/lib/jta-1.0.1B.jar
CP=$CP:$CRAWLER_HOME/lib/mysql-connector-java-3.1.10-bin.jar
CP=$CP:$CRAWLER_HOME/lib/oro-2.0.8.jar
CP=$CP:$CRAWLER_HOME/lib/persistence-api-1.0.jar
CP=$CP:$CRAWLER_HOME/lib/poi-2.5.1.jar
CP=$CP:$CRAWLER_HOME/lib/spring-2.0.jar
CP=$CP:$CRAWLER_HOME/lib/standard-1.1.2.jar
CP=$CP:$CRAWLER_HOME/lib/xalan-2.7.0.jar
CP=$CP:$CRAWLER_HOME/lib/antlr-2.7.6.jar
CP=$CP:$CRAWLER_HOME/lib/asm-2.2.1.jar                        
CP=$CP:$CRAWLER_HOME/lib/quartz-1.5.2.jar                        
CP=$CP:$CRAWLER_HOME/lib/mcc-1.0.jar                        
CP=$CP:$CRAWLER_HOME/lib/proxool-0.8.3.jar                        
CP=$CP:$CRAWLER_HOME/lib/nameserver.jar                        
CP=$CP:$CRAWLER_HOME/lib/jndi-1.2.1.jar                        
CP=$CP:$CRAWLER_HOME/lib/c3p0-0.9.1.jar                        
#echo $CP
configFile=conf/controller_config.properties
mainClass=com.feedsky.command.Controller
java -Dcontroller=1 $JAVA_OPTS -classpath $CP $mainClass $configFile &
exit;
