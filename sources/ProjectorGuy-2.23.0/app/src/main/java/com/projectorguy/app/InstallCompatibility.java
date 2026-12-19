package com.projectorguy.app;
import java.util.Set;
/** Destructive replacement is distinct from a normal, data-preserving update. */
final class InstallCompatibility {
 enum Route { NEW_INSTALL, UPDATE, REPLACE, BLOCK }
 static Route route(boolean installed,long oldVersion,long newVersion,Set<String> oldSigners,Set<String> newSigners,Set<String> newHistory,boolean trustedDownload,boolean protectedApp){
  if(newSigners==null||newSigners.isEmpty())return Route.BLOCK;
  if(!installed)return Route.NEW_INSTALL;
  if(newVersion<oldVersion||oldSigners==null||oldSigners.isEmpty())return Route.BLOCK;
  if(oldSigners.equals(newSigners))return Route.UPDATE;
  if(oldSigners.size()==1&&newSigners.size()==1&&newHistory!=null&&newHistory.containsAll(oldSigners))return Route.UPDATE;
  return trustedDownload&&!protectedApp?Route.REPLACE:Route.BLOCK;
 }
}
