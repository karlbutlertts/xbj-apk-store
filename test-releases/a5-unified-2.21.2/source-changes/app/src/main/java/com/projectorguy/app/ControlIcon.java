package com.projectorguy.app;
import android.content.Context;import android.graphics.*;import android.view.View;
/** Small vector control icons, no bitmap allocation or icon font dependency. */
public final class ControlIcon extends View {
 final Paint p=new Paint(3);final int kind;
 public ControlIcon(Context c,int k){super(c);kind=k;setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);setFocusable(false);}
 protected void onDraw(Canvas c){super.onDraw(c);c.save();c.scale(getWidth()/40f,getHeight()/40f);p.setColor(LauncherTheme.light()?0xff0968df:0xff9ddfff);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2.3f);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);
 switch(kind){
 case 0:for(int x:new int[]{7,27})for(int y:new int[]{7,27}){c.drawLine(x,y,x+6,y,p);c.drawLine(x,y,x,y+6,p);}c.drawCircle(20,20,4,p);break;
 case 1:case 3:Path q=new Path();q.moveTo(11,8);q.lineTo(29,8);q.lineTo(35,32);q.lineTo(5,32);q.close();c.drawPath(q,p);if(kind==3)for(int x:new int[]{7,32})for(int y:new int[]{8,32})c.drawCircle(x,y,2,p);break;
 case 2:c.drawLine(7,16,7,7,p);c.drawLine(7,7,16,7,p);c.drawLine(7,7,17,17,p);c.drawLine(33,24,33,33,p);c.drawLine(33,33,24,33,p);c.drawLine(33,33,23,23,p);break;
 case 4:for(int r:new int[]{15,10,5})c.drawArc(20-r,27-r,20+r,27+r,220,100,false,p);c.drawCircle(20,29,1,p);break;
 case 5:Path bt=new Path();bt.moveTo(18,4);bt.lineTo(28,13);bt.lineTo(12,27);bt.moveTo(18,36);bt.lineTo(28,27);bt.lineTo(12,13);bt.moveTo(18,4);bt.lineTo(18,36);c.drawPath(bt,p);break;
 case 6:c.drawLine(20,5,20,26,p);c.drawLine(12,19,20,27,p);c.drawLine(20,27,28,19,p);c.drawLine(6,27,6,34,p);c.drawLine(6,34,34,34,p);c.drawLine(34,34,34,27,p);break;
 case 7:c.drawRoundRect(5,10,35,31,4,4,p);c.drawLine(13,4,20,10,p);c.drawLine(27,4,20,10,p);break;
 case 8:Path play=new Path();play.moveTo(12,8);play.lineTo(31,20);play.lineTo(12,32);play.close();c.drawPath(play,p);break;
 case 9:c.drawRoundRect(5,5,35,16,3,3,p);c.drawRoundRect(5,23,35,34,3,3,p);c.drawCircle(11,10,1,p);c.drawCircle(11,28,1,p);break;
 case 10:c.drawArc(7,6,33,34,180,180,false,p);c.drawRoundRect(5,19,11,32,2,2,p);c.drawRoundRect(29,19,35,32,2,2,p);break;
 case 12:for(int y:new int[]{10,20,30})c.drawLine(5,y,35,y,p);c.drawCircle(13,10,3,p);c.drawCircle(27,20,3,p);c.drawCircle(17,30,3,p);break;
 case 13:c.drawArc(5,7,35,37,180,180,false,p);c.drawLine(20,22,29,12,p);c.drawCircle(20,22,3,p);c.drawLine(7,30,33,30,p);break;
 case 14:c.drawArc(10,5,30,28,180,180,false,p);c.drawLine(10,16,10,27,p);c.drawLine(30,16,30,27,p);c.drawLine(7,29,33,29,p);c.drawArc(16,28,24,37,0,180,false,p);break;
 case 16:c.drawRoundRect(11,3,29,37,4,4,p);c.drawLine(17,7,23,7,p);c.drawCircle(20,32,1,p);break;
 case 17:c.drawLine(33,20,7,20,p);c.drawLine(7,20,17,10,p);c.drawLine(7,20,17,30,p);break;
 case 18:c.drawLine(7,20,33,20,p);c.drawLine(33,20,23,10,p);c.drawLine(33,20,23,30,p);break;
 case 19:c.drawRoundRect(10,11,30,35,3,3,p);c.drawLine(7,10,33,10,p);c.drawLine(15,5,25,5,p);c.drawLine(16,17,16,29,p);c.drawLine(24,17,24,29,p);break;
 case 20:for(int x:new int[]{7,23})for(int y:new int[]{7,23})c.drawRoundRect(x,y,x+10,y+10,2,2,p);break;
 case 21:c.drawLine(7,21,16,30,p);c.drawLine(16,30,34,10,p);break;
 case 15:c.drawCircle(20,20,14,p);c.drawLine(20,11,20,21,p);c.drawLine(20,21,28,25,p);break;
 default:c.drawRoundRect(5,7,35,33,3,3,p);c.drawCircle(27,14,3,p);Path pic=new Path();pic.moveTo(7,30);pic.lineTo(17,18);pic.lineTo(24,26);pic.lineTo(29,22);pic.lineTo(34,30);c.drawPath(pic,p);
 }c.restore();}
}
