package com.projectorguy.app;
import android.content.Context;import android.graphics.*;import android.graphics.drawable.Drawable;
/** Local, full-bleed fallback. Never substitutes a different programme's artwork. */
public final class ServiceArtwork extends Drawable {
 final Paint p=new Paint(3);final Drawable icon;final String label;final int color;
 public ServiceArtwork(Context c,String pkg){Drawable found=null;String name="Your apps";try{found=c.getPackageManager().getApplicationIcon(pkg);name=c.getPackageManager().getApplicationLabel(c.getPackageManager().getApplicationInfo(pkg,0)).toString();}catch(Exception ignored){}icon=found;label=name;color=pkg.contains("netflix")?0xff5b0713:pkg.contains("disney")?0xff075770:pkg.contains("youtube")?0xff812020:pkg.contains("amazon")?0xff075979:pkg.contains("beeb")||pkg.contains("bbc")?0xff601449:pkg.contains("ITV")||pkg.contains("itv")?0xff547126:0xff17395a;}
 public void draw(Canvas c){Rect b=getBounds();p.setShader(new LinearGradient(b.left,b.top,b.right,b.bottom,color,0xff080f1c,Shader.TileMode.CLAMP));c.drawRect(b,p);p.setShader(null);float unit=Math.min(b.width(),b.height());int size=(int)(unit*.38f);int x=(int)(b.centerX()-size*.5f),y=(int)(b.centerY()-size*.72f);if(icon!=null){icon.setBounds(x,y,x+size,y+size);icon.draw(c);}p.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));p.setTextAlign(Paint.Align.CENTER);p.setTextSize(unit*.085f);p.setColor(Color.WHITE);String text=label;while(text.length()>4&&p.measureText(text)>b.width()*.75f)text=text.substring(0,text.length()-2)+"…";c.drawText(text,b.centerX(),b.centerY()+unit*.28f,p);}
 public void setAlpha(int a){}public void setColorFilter(ColorFilter f){}public int getOpacity(){return PixelFormat.OPAQUE;}
}
