package com.projectorguy.phoneremote;
import java.net.*;import java.io.*;import java.nio.charset.StandardCharsets;import java.util.*;import java.util.concurrent.*;
final class RemoteHttpServer implements AutoCloseable {
 interface Backend {Reply handle(String path,String body,Map<String,String> headers,String peer)throws Exception;}
 static final class Reply {final int code;final String body;Reply(int c,String b){code=c;body=b;}}
 final ServerSocket server;private final Backend backend;private final String page;private volatile boolean stopped;
 private final ThreadPoolExecutor pool=new ThreadPoolExecutor(2,4,15,TimeUnit.SECONDS,new ArrayBlockingQueue<Runnable>(12));
 RemoteHttpServer(InetAddress address,int port,String html,Backend b)throws IOException{server=new ServerSocket();server.bind(new InetSocketAddress(address,port),8);page=html;backend=b;new Thread(()->{while(!stopped)try{Socket client=server.accept();try{pool.execute(()->serve(client));}catch(RejectedExecutionException e){client.close();}}catch(IOException e){if(stopped)break;}},"PhoneRemoteHttp").start();}
 String authority(){return server.getInetAddress().getHostAddress()+":"+server.getLocalPort();}
 private static String line(InputStream in,int limit)throws IOException{ByteArrayOutputStream b=new ByteArrayOutputStream();for(int i=0;i<limit;i++){int n=in.read();if(n<0)throw new EOFException();if(n==10)return b.toString("US-ASCII").replace("\r","");b.write(n);}throw new IOException("Header too large");}
 private void serve(Socket client){try(Socket s=client){s.setTcpNoDelay(true);s.setSoTimeout(3500);InputStream in=s.getInputStream();String[] first=line(in,1024).split(" ");if(first.length!=3){write(s,400,"Bad request",false);return;}Map<String,String> h=new HashMap<>();int bytes=0;while(true){String l=line(in,2048);bytes+=l.length();if(bytes>8192)throw new IOException("Headers too large");if(l.isEmpty())break;int colon=l.indexOf(':');if(colon<1)throw new IOException("Invalid header");String key=l.substring(0,colon).toLowerCase(Locale.ROOT);if(h.put(key,l.substring(colon+1).trim())!=null)throw new IOException("Duplicate header");}
  if(!authority().equals(h.get("host"))||h.containsKey("transfer-encoding")){write(s,403,"Forbidden",false);return;}
  if(first[0].equals("GET")&&first[1].equals("/")){write(s,200,page,true);return;}
  if(!first[0].equals("POST")||!first[1].matches("/api/(pair|command|status|disconnect)")){write(s,404,"Not found",false);return;}
  if(!("http://"+authority()).equals(h.get("origin"))){write(s,403,"Open this remote directly on your local Wi-Fi",false);return;}
  int length;try{length=Integer.parseInt(h.getOrDefault("content-length","-1"));}catch(Exception e){length=-1;}if(length<0||length>4096){write(s,413,"Request too large",false);return;}byte[] body=new byte[length];new DataInputStream(in).readFully(body);Reply r=backend.handle(first[1],new String(body,StandardCharsets.UTF_8),h,s.getInetAddress().getHostAddress());write(s,r.code,r.body,false);
 }catch(Exception ignored){}}
 private static void write(Socket socket,int code,String text,boolean html)throws IOException{byte[] b=text.getBytes(StandardCharsets.UTF_8);String h="HTTP/1.1 "+code+" Response\r\nContent-Type: "+(html?"text/html":"application/json")+"; charset=utf-8\r\nContent-Length: "+b.length+"\r\nConnection: close\r\nCache-Control: no-store\r\nX-Content-Type-Options: nosniff\r\nX-Frame-Options: DENY\r\nReferrer-Policy: no-referrer\r\nContent-Security-Policy: default-src 'none'; style-src 'unsafe-inline'; script-src 'unsafe-inline'; connect-src 'self'; frame-ancestors 'none'\r\n\r\n";ByteArrayOutputStream packet=new ByteArrayOutputStream();packet.write(h.getBytes(StandardCharsets.US_ASCII));packet.write(b);socket.getOutputStream().write(packet.toByteArray());socket.getOutputStream().flush();}
 public void close(){stopped=true;try{server.close();}catch(IOException ignored){}pool.shutdownNow();}
}
