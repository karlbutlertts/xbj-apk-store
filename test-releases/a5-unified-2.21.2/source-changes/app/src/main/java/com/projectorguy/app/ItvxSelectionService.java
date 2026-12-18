package com.projectorguy.app;

import android.accessibilityservice.AccessibilityService;
import android.content.Intent;
import android.graphics.*;
import android.os.*;
import android.view.*;
import android.view.accessibility.*;
import java.util.concurrent.*;

/** Observes native ITVX focus only. Never requests or filters remote key events. */
public final class ItvxSelectionService extends AccessibilityService {
 public static volatile boolean bound;
 private final Handler main=new Handler(Looper.getMainLooper());
 private final ExecutorService worker=Executors.newSingleThreadExecutor();
 private WindowManager windows; private Shade shade; private boolean connected,attached,queued,loading;
 private long generation,lastTreeScan; private AccessibilityNodeInfo pendingSource; private final Runnable refresh=this::refresh;
 @Override public void onServiceConnected(){connected=true;bound=true;HelperReadiness.changed();windows=(WindowManager)getSystemService(WINDOW_SERVICE);shade=new Shade();schedule();}
 @Override public void onAccessibilityEvent(AccessibilityEvent e){
  String pkg=String.valueOf(e.getPackageName());int type=e.getEventType();if(getPackageName().equals(pkg)){if(type==AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED&&String.valueOf(e.getClassName()).contains("Activity")){generation++;hide();}return;}
  if(type==AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED&&!pkg.equals("air.ITVMobilePlayer")){generation++;hide();return;}
  if(!pkg.equals("air.ITVMobilePlayer")&&type!=AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED)return;
  if(type==AccessibilityEvent.TYPE_VIEW_FOCUSED||type==AccessibilityEvent.TYPE_VIEW_SELECTED||type==AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED){if(pendingSource!=null)pendingSource.recycle();pendingSource=e.getSource();}
  generation++;schedule();
 }
 private void schedule(){if(connected&&!queued){queued=true;main.postDelayed(refresh,16);}}
 private AccessibilityNodeInfo focusedPoster(AccessibilityNodeInfo node){
  if((node.isFocused()||node.isAccessibilityFocused()||node.isSelected())&&!poster(node).isEmpty())return AccessibilityNodeInfo.obtain(node);
  for(int i=0;i<node.getChildCount();i++){AccessibilityNodeInfo c=node.getChild(i);if(c==null)continue;try{AccessibilityNodeInfo f=focusedPoster(c);if(f!=null)return f;}finally{c.recycle();}}return null;
 }
 private Rect poster(AccessibilityNodeInfo focus){
  AccessibilityNodeInfo node=focus==null?null:AccessibilityNodeInfo.obtain(focus);
  int w=getResources().getDisplayMetrics().widthPixels,h=getResources().getDisplayMetrics().heightPixels;
  try{for(int i=0;node!=null&&i<7;i++){
   Rect r=new Rect();node.getBoundsInScreen(r);Rect visible=new Rect(r);
   if(node.isVisibleToUser()&&r.width()>60*w/1280f&&r.width()<w*.45f&&r.height()>r.width()*1.1f&&r.height()<r.width()*2.3f&&visible.intersect(0,0,w,h)&&visible.width()*visible.height()>r.width()*r.height()*.65f)return r;
   AccessibilityNodeInfo parent=node.getParent();node.recycle();node=parent;
  }}finally{if(node!=null)node.recycle();}return new Rect();
 }
 private void refresh(){
  queued=false;if(!connected)return;if(loading){schedule();return;}loading=true;
  AccessibilityNodeInfo source=pendingSource;pendingSource=null;final long token=generation;
  worker.execute(()->{Rect rect=new Rect();boolean defer=false;AccessibilityNodeInfo root=null,focus=null;
   try{
    // Focus-event sources avoid a full cross-process accessibility tree walk.
    if(source!=null&&"air.ITVMobilePlayer".contentEquals(source.getPackageName()))rect=poster(source);
    if(rect.isEmpty()){
     root=getRootInActiveWindow();if(root!=null&&"air.ITVMobilePlayer".contentEquals(root.getPackageName())){
      focus=root.findFocus(AccessibilityNodeInfo.FOCUS_INPUT);if(focus!=null)rect=poster(focus);
      if(rect.isEmpty()&&SystemClock.uptimeMillis()-lastTreeScan<250)defer=true;
      if(rect.isEmpty()&&!defer){lastTreeScan=SystemClock.uptimeMillis();if(focus!=null)focus.recycle();focus=focusedPoster(root);if(focus!=null)rect=poster(focus);}
     }
    }
   }catch(Exception ignored){}finally{if(focus!=null)focus.recycle();if(root!=null)root.recycle();if(source!=null)source.recycle();}
   final Rect target=rect;final boolean keep=defer;
   main.post(()->{loading=false;if(!connected)return;if(token!=generation){schedule();return;}if(!target.isEmpty())show(target);else if(!keep)hide();});
  });
 }
 private void show(Rect rect){
  if(!connected)return;if(attached&&shade.rect.equals(rect))return;shade.rect.set(rect);
  if(!attached){WindowManager.LayoutParams p=new WindowManager.LayoutParams(-1,-1,WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,PixelFormat.TRANSLUCENT);p.gravity=Gravity.TOP|Gravity.LEFT;windows.addView(shade,p);attached=true;}
  shade.invalidate();
 }
 private void hide(){if(shade!=null&&!shade.rect.isEmpty()){shade.rect.setEmpty();shade.invalidate();}}
 private void detach(){if(attached){try{windows.removeView(shade);}catch(Exception ignored){}attached=false;}}
 @Override public void onInterrupt(){hide();}
 @Override public boolean onUnbind(Intent intent){connected=false;bound=false;HelperReadiness.changed();main.removeCallbacksAndMessages(null);detach();return super.onUnbind(intent);}
 @Override public void onDestroy(){connected=false;bound=false;HelperReadiness.changed();main.removeCallbacksAndMessages(null);if(pendingSource!=null)pendingSource.recycle();pendingSource=null;worker.shutdownNow();detach();super.onDestroy();}
 private final class Shade extends View{
  final Rect rect=new Rect();final RectF box=new RectF();final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
  Shade(){super(ItvxSelectionService.this);setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);paint.setColor(0x70000000);paint.setStyle(Paint.Style.FILL);}
  @Override protected void onDraw(Canvas c){super.onDraw(c);if(rect.isEmpty())return;box.set(rect);float radius=8*getResources().getDisplayMetrics().widthPixels/1280f;c.drawRoundRect(box,radius,radius,paint);}
 }
}
