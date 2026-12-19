package com.projectorguy.app;
import android.content.*;
import java.util.concurrent.*;
/** Explicit opt-in picture profile. No polling; reapplied once when Home resumes. */
public final class SavedPictureSettings {
 static final String PREF="saved_picture_settings";
 static final ExecutorService IO=Executors.newSingleThreadExecutor();
 static int read(Object f,String method)throws Exception{return (Integer)f.getClass().getMethod(method).invoke(f);}
 static int quality(Object f,int p)throws Exception{return (Integer)f.getClass().getMethod("getPictureQuality",int.class).invoke(f,p);}
 static void mode(Object f,int m)throws Exception{f.getClass().getMethod("setPictureMode",int.class).invoke(f,m);}
 static void quality(Object f,int p,int v)throws Exception{f.getClass().getMethod("setPictureQuality",int.class,int.class).invoke(f,p,v);}
 static Object factory(Context c)throws Exception{Object f=PictureModeBridge.getFactoryManager(c);if(f==null)throw new Exception("Factory picture service unavailable");return f;}
 static void apply(Object f,int brightness,int contrast)throws Exception{
  if(brightness<0||brightness>100||contrast<0||contrast>100)throw new Exception("Invalid picture values");
  if(read(f,"getPictureMode")!=5)mode(f,5);
  if(quality(f,0)!=brightness)quality(f,0,brightness);
  if(quality(f,1)!=contrast)quality(f,1,contrast);
  if(read(f,"getPictureMode")!=5||quality(f,0)!=brightness||quality(f,1)!=contrast)throw new Exception("Factory service did not retain the requested values");
 }
 public static void restoreOnHome(Context c){Context app=c.getApplicationContext();SharedPreferences p=app.getSharedPreferences(PREF,0);if(!p.getBoolean("enabled",false))return;IO.execute(()->{try{apply(factory(app),p.getInt("brightness",50),p.getInt("contrast",50));android.util.Log.i("PGSavedPicture","Saved profile readback verified");}catch(Exception e){android.util.Log.e("PGSavedPicture","Profile not applied",e);}});}
}
