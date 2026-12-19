package com.projectorguy.cinema;
import android.content.Context;import android.graphics.Matrix;import android.graphics.drawable.Drawable;import android.widget.ImageView;
final class RightAlignedArtwork extends ImageView {
 RightAlignedArtwork(Context c){super(c);super.setScaleType(ScaleType.MATRIX);}
 @Override public void setScaleType(ScaleType ignored){super.setScaleType(ScaleType.MATRIX);}
 @Override public void setImageDrawable(Drawable d){super.setImageDrawable(d);alignRight();}
 @Override protected void onSizeChanged(int w,int h,int oldw,int oldh){super.onSizeChanged(w,h,oldw,oldh);alignRight();}
 private void alignRight(){Drawable d=getDrawable();if(d==null||d.getIntrinsicWidth()<=0||d.getIntrinsicHeight()<=0||getWidth()<=0||getHeight()<=0)return;float scale=Math.max((float)getWidth()/d.getIntrinsicWidth(),(float)getHeight()/d.getIntrinsicHeight());Matrix m=new Matrix();m.setScale(scale,scale);m.postTranslate(getWidth()-d.getIntrinsicWidth()*scale,(getHeight()-d.getIntrinsicHeight()*scale)/2);super.setImageMatrix(m);}
}
