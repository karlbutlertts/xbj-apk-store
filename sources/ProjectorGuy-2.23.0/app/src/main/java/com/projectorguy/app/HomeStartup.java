package com.projectorguy.app;
import android.content.*;import java.io.*;import java.util.concurrent.atomic.AtomicBoolean;import org.w3c.dom.*;import javax.xml.parsers.*;import javax.xml.transform.*;import javax.xml.transform.dom.DOMSource;import javax.xml.transform.stream.StreamResult;
/** Uses the OEM Boot App preference; keeps the OEM Home marker so its picker lists our app. */
public final class HomeStartup {
 private static final AtomicBoolean started=new AtomicBoolean();
 private static String q(String s){return "'"+s.replace("'","'\\''")+"'";}
 private static String root(LocalAdb a,String c)throws Exception{return TouchOverlayControl.run(a,"su 0 sh -c "+q(c));}
 private static Element entry(Document d,String key){NodeList nodes=d.getDocumentElement().getChildNodes();for(int i=0;i<nodes.getLength();i++)if(nodes.item(i) instanceof Element&&key.equals(((Element)nodes.item(i)).getAttribute("name")))return (Element)nodes.item(i);return null;}
 static void configure(Context c,LocalAdb adb,boolean useNew,String stock)throws Exception {
  if(!android.os.Build.DEVICE.startsWith("pioneer5"))return;
  int user=android.os.Process.myUid()/100000;String dir="/data/user/"+user+"/com.zhiying.settings/shared_prefs",file=dir+"/com.zhiying.settings.xml";
  String xml=root(adb,"if [ -f "+q(file)+" ]; then cat "+q(file)+"; else echo '<map/>'; fi");
  if(xml.toUpperCase(java.util.Locale.ROOT).contains("<!DOCTYPE"))throw new IOException("Unexpected XML document type");DocumentBuilderFactory f=DocumentBuilderFactory.newInstance();Document d=f.newDocumentBuilder().parse(new ByteArrayInputStream(xml.getBytes("UTF-8")));if(!"map".equals(d.getDocumentElement().getTagName()))throw new IOException("Unexpected factory Boot app settings");
  android.content.SharedPreferences p=c.getSharedPreferences("home_upgrade",0);Element e=entry(d,"start_open_app");String before=e==null?"":e.getTextContent();if(!p.contains("factory_boot_app_original"))p.edit().putString("factory_boot_app_original",before).commit();String desired=useNew?c.getPackageName():p.getString("factory_boot_app_original","");if(e==null){e=d.createElement("string");e.setAttribute("name","start_open_app");d.getDocumentElement().appendChild(e);}e.setTextContent(desired);
  StringWriter out=new StringWriter();TransformerFactory.newInstance().newTransformer().transform(new DOMSource(d),new StreamResult(out));String encoded=android.util.Base64.encodeToString(out.toString().getBytes("UTF-8"),android.util.Base64.NO_WRAP);int uid=c.getPackageManager().getApplicationInfo("com.zhiying.settings",0).uid;
  root(adb,"am force-stop com.zhiying.settings; mkdir -p "+q(dir)+"; echo "+q(encoded)+" | base64 -d > "+q(file+".pg-tmp")+"; chown "+uid+":"+uid+" "+q(file+".pg-tmp")+"; chmod 660 "+q(file+".pg-tmp")+"; mv "+q(file+".pg-tmp")+" "+q(file)+"; restorecon "+q(file));
  Document check=f.newDocumentBuilder().parse(new ByteArrayInputStream(root(adb,"cat "+q(file)).getBytes("UTF-8")));Element saved=entry(check,"start_open_app");if(saved==null||!desired.equals(saved.getTextContent()))throw new IOException("Factory Boot app choice did not save");
  if(stock!=null&&!stock.equals(c.getPackageName())&&stock.matches("[A-Za-z0-9_.]+"))root(adb,"settings put global nl_curr_home_launcher "+q(stock));p.edit().putString("boot_choice_verified",useNew?"new":"old").commit();
 }
 public static void homeCreated(Context context){Context c=context.getApplicationContext();if(!android.os.Build.DEVICE.startsWith("pioneer5")||!"new".equals(c.getSharedPreferences("home_upgrade",0).getString("choice",""))||!started.compareAndSet(false,true))return;new Thread(()->{try(LocalAdb adb=new LocalAdb(c,8000)){int user=android.os.Process.myUid()/100000;root(adb,"cmd package set-home-activity --user "+user+" com.projectorguy.app/com.projectorguy.cinema.MainActivity");String r=root(adb,"cmd package resolve-activity --brief --user "+user+" -a android.intent.action.MAIN -c android.intent.category.HOME");android.util.Log.i("PGHomeChoice","Startup Home assignment: "+r);LauncherUpdateSetup.ensure(c);}catch(Exception e){android.util.Log.w("PGHomeChoice","Startup Home assignment failed",e);}},"PGHomeStartup").start();}
}
