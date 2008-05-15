package com.feedsky.search.util;
/**
 * History:
 * ========================================================
 * 功能：    发送Email类
 * 作者:     Tony Luo
 * 创建日期： 2006-01-08
 */


public class MailSender
{
//  //文本邮件
//  public final static int TEXT = 1;
//
//  //HTML邮件
//  public final static int HTML = 2;
//
//
//  public static void send(String subject, String message, String toAddress)
//           throws Exception
//  {
//    send(subject,message,new String[]{toAddress},TEXT,true,false);
//  }
//
//  public static void send(String subject, String message, String toAddress,int type)
//           throws Exception
//  {
//    send(subject,message,new String[]{toAddress},type,true,false);
//  }
//
//  public static void send(String subject, String message,
//                          String[] toaddress, int type,
//                          boolean auth, boolean starttls)
//    throws Exception
//  {
//    if (toaddress == null || toaddress.length == 0
//        || subject == null || message == null)
//      throw new java.lang.IllegalArgumentException("Please input legal Argument!");
//
//    try
//    {
//      Properties props = new Properties();
//      props.put("mail.smtp.host", Configuration.getValue(Globals.MAIL_SERVER));
//
//      //是否需要身份认证
//      props.put("mail.smtp.auth", String.valueOf(auth));
//      //设置starttls,Gmail设置为True
//      props.put("mail.smtp.starttls.enable",String.valueOf(starttls));
//
//
//      Session sendMailSession = Session.getInstance(props, null);
//      Message newMessage = new MimeMessage(sendMailSession);
//      newMessage.setFrom(new InternetAddress(Configuration.getValue(Globals.MAIL_USER)));
//
//      InternetAddress[] intnetAddress = new InternetAddress[toaddress.length];
//      for (int i = 0; i < toaddress.length; i++)
//      {
//        intnetAddress[i] = new InternetAddress(toaddress[i]);
//      }
//
//      newMessage.setRecipients(javax.mail.Message.RecipientType.TO,
//                              intnetAddress);
//
//      newMessage.setSubject(subject);
//      newMessage.setSentDate(new Date());
//      if (type == TEXT)
//      {
//        newMessage.setText(message);
//      } else if (type == HTML)
//      {
//        newMessage.setContent(message, "text/html;charset=gb2312");
//      }
//      newMessage.saveChanges();
//      Transport transport = sendMailSession.getTransport("smtp");
//
//      transport.connect(Configuration.getValue(Globals.MAIL_SERVER)
//                        , Configuration.getValue(Globals.MAIL_USER)
//                        , Configuration.getValue(Globals.MAIL_PASS));
//      transport.sendMessage(newMessage, newMessage.getAllRecipients());
//      transport.close();
//    }
//    catch (Exception exp)
//    {
//      throw exp;
//    }
//  }
//
//  public static void send(String subject, String message,
//                          String toaddress[], int type,String mailServer,
//                          String mailUser, String mailPassword,
//                          boolean auth, boolean starttls )
//    throws Exception
//  {
//    if (toaddress == null || toaddress.length == 0
//        || subject == null || message == null)
//      throw new java.lang.IllegalArgumentException("Please input legal Argument!");
//
//    try
//    {
//      Properties props = new Properties();
//      props.put("mail.smtp.host",mailServer);
//      props.put("mail.smtp.starttls.enable",String.valueOf(starttls));
//      props.put("mail.smtp.auth", String.valueOf(auth));
//
//      Session sendMailSession = Session.getInstance(props, null);
//      Message newMessage = new MimeMessage(sendMailSession);
//      newMessage.setFrom(new InternetAddress(mailUser));
//
//      InternetAddress[] intnetAddress = new InternetAddress[toaddress.length];
//      for (int i = 0; i < toaddress.length; i++)
//      {
//        intnetAddress[i] = new InternetAddress(toaddress[i]);
//      }
//
//      newMessage.setRecipients(javax.mail.Message.RecipientType.TO,
//                              intnetAddress);
//
//
//      newMessage.setSubject(subject);
//      newMessage.setSentDate(new Date());
//      if (type == TEXT)
//      {
//        newMessage.setText(message);
//      } else if (type == HTML)
//      {
//        newMessage.setContent(message, "text/html;charset=gb2312");
//      }
//      newMessage.saveChanges();
//      Transport transport = sendMailSession.getTransport("smtp");
//      transport.connect(mailServer
//                        , mailUser
//                        , mailPassword);
//
//      transport.sendMessage(newMessage, newMessage.getAllRecipients());
//      transport.close();
//    }
//    catch (Exception exp)
//    {
//      throw exp;
//    }
//  }
//
//
//  public static void main(String[] args) throws Exception
//  {
//    for (int i = 100; i < 9000; i++)
//    {
//      long start = System.currentTimeMillis();
//      String[] arrAcceptAddress = new String[] {"tony_test163@163.com"};
//      send("subject"+i,"content"+i,arrAcceptAddress, TEXT , "smtp.sina.com",
//           "mytony_test@sina.com","2okmijn",true ,false );
//      System.out.println("I:"+i+" Time:"+ (System.currentTimeMillis() - start));
//
//    }
//
//  }
}
