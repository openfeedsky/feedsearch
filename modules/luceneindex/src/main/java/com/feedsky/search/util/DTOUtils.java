package com.feedsky.search.util;
/**
 * History:
 * ========================================================
 * 功能：    数据传输公共方法。
 * 作者:     Tony Luo
 * 创建日期： 2006-11-04
 */
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.sql.ResultSet;
import org.apache.commons.beanutils.PropertyUtils;

public class DTOUtils
{

  /**
   * 描述：将源对象中的属性拷贝到目标对象中
   * @param originObj 源对象
   * @param targetObj 目标对象
   * @throws CopyPropertyException
   */
  public static void copyProperyToMethod(Object originObj, Object targetObj)
      throws  Exception
  {
    String fieldValue;
    Class type;
    Field field;
    try
    {
      Field[] fields = originObj.getClass().getDeclaredFields();
      for (int i = 0; i < fields.length; i++)
      {
        type = fields[i].getType();
        field = fields[i];
        if (type.equals(String.class))
        {
          fieldValue = (String)PropertyUtils.getProperty(originObj,field.getName());

          Class[] pm = new Class[1];
          pm[0] = String.class;
          Object[] in = new Object[1];
          in[0] = fieldValue;

          StringBuilder nameBuffer = new StringBuilder();
          nameBuffer.append("set");
          nameBuffer.append(field.getName().substring(0, 1).toUpperCase());
          nameBuffer.append(field.getName().substring(1));
          String methodName = nameBuffer.toString();
          try
          {
            Method method = targetObj.getClass().getDeclaredMethod(
                methodName, pm);
            method.invoke(targetObj, in);
          }
          catch (NoSuchMethodException nmException)
          {
            System.out.println("Exception:" + nmException.getMessage());
          }
        }
      }
    }
    catch (Exception ex)
    {
      throw new Exception(ex.getMessage());
    }
  }

  /**
   * 用来在两个Item间传输内容
   */
  public static void transferItem(Object originObj, Object targetObj)
  {
    try
    {
      Method[] arrMethod = originObj.getClass().getDeclaredMethods();
      for (int i = 0; i < arrMethod.length; i++)
      {
//        arrMethod[i].getName()
      }
    } catch (Exception ex)
    {

    }
  }


  public static void copyProperyFromMethod(Object originObj, Object targetObj)
      throws  Exception
  {
    try
    {
      Field[] fields = targetObj.getClass().getDeclaredFields();
      for (int i = 0; i < fields.length; i++)
      {
        Field field = fields[i];
        StringBuilder methodName = new StringBuilder();
        methodName.append("get");
        methodName.append(field.getName().substring(0, 1).toUpperCase());
        methodName.append(field.getName().substring(1).toLowerCase());

        try
        {

          Method method = originObj.getClass().getDeclaredMethod(methodName.
              toString(), null);
          String strValue = (String) method.invoke(originObj, null);

          PropertyUtils.setProperty(targetObj, field.getName(), strValue);
        }
        catch (Exception ex)
        {
          System.out.println("Exception:" + ex.getMessage());
        }
      }
    }
    catch (Exception ex)
    {
      throw new Exception(ex.getMessage());
    }
  }

  /** @todo  */
  public static void transferFromRSToObject(ResultSet rs, Object targetObj)
      throws  Exception
  {
    Class type;
    Field[] fields = targetObj.getClass().getDeclaredFields();
    for (int i = 0; i < fields.length; i++)
    {

    }
  }

  public static String getPropertyValue(Object objBean, String property)
  {
    StringBuilder methodName = new StringBuilder();
    methodName.append("get");
    methodName.append(property.substring(0, 1).toUpperCase());
    methodName.append(property.substring(1).toLowerCase());

    String strProperty = "";
    try
    {
      Method method = objBean.getClass().getDeclaredMethod(
          methodName.toString(), null);
      strProperty = (String) method.invoke(objBean, null);
    }
    catch (Exception ex)
    {
      System.out.println("Exception:" + ex.getMessage());
    }
    return strProperty;
  }

  public static void main(String[] args) throws Exception
  {
//        ArticleForm form = new ArticleForm();
//        T_atc_articleTableRecord entity = new T_atc_articleTableRecord();
//        form.setAtc_browsetimes("1111");
//        form.setAtc_code("1");
//        form.setAtc_content("COntent");
//        form.setAtc_title("Title");
//        form.setAtc_link("link");
//        copyProperyToMethod(form,entity);


//          ArticleForm form = new ArticleForm();
//          T_atc_articleTableRecord entity = new T_atc_articleTableRecord();
//          entity.setAtc_browsetimes("1111");
//          entity.setAtc_code("1");
//          entity.setAtc_content("COntent");
//          entity.setAtc_title("Title");
//          entity.setAtc_link("link");
//          copyProperyFromMethod(entity,form);
//
//
//          System.out.println("titile ["+form.getAtc_title()+"]");

  }

}
