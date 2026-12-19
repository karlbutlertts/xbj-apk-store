package com.projectorguy.app;
import java.util.*;
/** Per-package/version suppression survives changes to the surrounding update batch. */
final class UpdateOfferPolicy {
 static final class Offer {final String pkg;final long version;Offer(String pkg,long version){this.pkg=pkg;this.version=version;}}
 static List<Offer> select(Collection<Offer> candidates,Map<String,Long> installed,Map<String,Long> shown){LinkedHashMap<String,Offer> result=new LinkedHashMap<>();for(Offer a:candidates){if(a==null||a.pkg==null||a.pkg.isEmpty()||!installed.containsKey(a.pkg))continue;long local=installed.get(a.pkg),seen=shown.getOrDefault(a.pkg,0L);if(local<0||a.version<=0||a.version<=local||a.version<=seen)continue;Offer old=result.get(a.pkg);if(old==null||a.version>old.version)result.put(a.pkg,a);}return new ArrayList<>(result.values());}
 static Map<String,Long> markShown(Map<String,Long> previous,Collection<Offer> offers){Map<String,Long> result=new LinkedHashMap<>(previous);for(Offer a:offers)if(a!=null&&a.pkg!=null&&!a.pkg.isEmpty()&&a.version>0)result.put(a.pkg,Math.max(result.getOrDefault(a.pkg,0L),a.version));return result;}
}
