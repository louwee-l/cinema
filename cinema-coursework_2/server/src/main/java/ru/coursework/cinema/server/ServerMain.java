package ru.coursework.cinema.server;
import com.caucho.hessian.server.HessianSkeleton; import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
public class ServerMain {
 public static void main(String[] args)throws Exception{
  CinemaServiceImpl service=new CinemaServiceImpl();
  HessianSkeleton skeleton = new HessianSkeleton(service, CinemaServiceImpl.class.getInterfaces()[0]);
  HttpServer server=HttpServer.create(new InetSocketAddress(8080),0);
  server.createContext("/cinema",exchange->{try{exchange.getResponseHeaders().set("Content-Type","application/x-hessian");exchange.sendResponseHeaders(200,0);skeleton.invoke(exchange.getRequestBody(),exchange.getResponseBody());}catch(Exception e){e.printStackTrace();}finally{exchange.close();}});
  server.start();System.out.println("Cinema server started: http://localhost:8080/cinema");
 }
}